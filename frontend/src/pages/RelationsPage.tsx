import { useEffect, useMemo, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import ForceGraph2D, { type ForceGraphMethods, type NodeObject, type LinkObject } from 'react-force-graph-2d';
import { api } from '../api';
import type { GraphData, GraphEdge, RelationType } from '../types';

const EDGE_COLOR: Record<RelationType, string> = { parent: '#16a34a', sister: '#db2777', play: '#2563eb', food: '#d97706' };
const LABELS: Record<RelationType, string> = { parent: 'Parent', sister: 'Sister', play: 'Plays with', food: 'Eats (food)' };
const CAT_RADIUS = 28;
const FOOD_RADIUS = 5;

type RNode = NodeObject<GraphData['nodes'][number]>;
type RLink = LinkObject<GraphData['nodes'][number], Pick<GraphEdge, 'label' | 'type'> & { curvature: number }>;

// The underlying force-graph library has a real `refresh()` method (forces a
// single repaint without restarting the simulation - used below after a lazy
// cat photo finishes loading), but the React wrapper's .d.ts doesn't expose it.
type ForceGraphMethodsWithRefresh<N, L> = ForceGraphMethods<N, L> & { refresh: () => void };

export default function RelationsPage() {
    const [graph, setGraph] = useState<GraphData | null>(null);
    const [searchParams, setSearchParams] = useSearchParams();
    const filterType = (searchParams.get('type') || '') as RelationType | '';
    const fgRef = useRef<ForceGraphMethodsWithRefresh<RNode, RLink> | undefined>(undefined);
    const containerRef = useRef<HTMLDivElement>(null);
    const imageCache = useRef<Record<string, HTMLImageElement>>({});
    const [size, setSize] = useState({ width: 800, height: 600 });

    useEffect(() => {
        api.graph().then(setGraph);
    }, []);

    // ForceGraph2D needs an explicit pixel width up front - passing no width
    // (or letting it guess before CSS has laid out the container) leaves the
    // simulation centered on a stale/smaller canvas than what's displayed,
    // which is what made the graph look off-center.
    useEffect(() => {
        function updateSize() {
            if (containerRef.current) {
                setSize({ width: containerRef.current.clientWidth, height: 600 });
            }
        }
        updateSize();
        window.addEventListener('resize', updateSize);
        return () => window.removeEventListener('resize', updateSize);
    }, []);

    const data = useMemo(() => {
        if (!graph) return { nodes: [] as GraphData['nodes'], links: [] as RLink[] };

        const links: RLink[] = (filterType ? graph.edges.filter((e) => e.type === filterType) : graph.edges)
            .map((e) => ({ source: e.from, target: e.to, label: e.label, type: e.type, curvature: 0 }));

        // Some node pairs have more than one relationship (e.g. Sue<->Shue are
        // both "sister" and "plays with"; Alisa<->Sue are both "parent" and
        // "plays with"). Without curvature those draw as one overlapping line,
        // hiding all but one relation - fan duplicates out instead.
        const pairGroups: Record<string, RLink[]> = {};
        links.forEach((l) => {
            const key = [l.source as string, l.target as string].sort().join('::');
            (pairGroups[key] = pairGroups[key] || []).push(l);
        });
        Object.values(pairGroups).forEach((group) => {
            group.forEach((l, i) => {
                l.curvature = group.length === 1 ? 0 : (i - (group.length - 1) / 2) * 0.4;
            });
        });

        const usedIds = new Set(links.flatMap((l) => [l.source as string, l.target as string]));
        const nodes = filterType ? graph.nodes.filter((n) => usedIds.has(n.id)) : graph.nodes;

        return { nodes, links };
    }, [graph, filterType]);

    // Longer link distance so nodes (now much bigger, with photos) have room to breathe.
    // Filtered-out nodes keep their old x/y from the larger "All" layout (the
    // library preserves positions across graphData updates by node id), so
    // after a filter change they can sit far apart even though there are only
    // 2-4 of them left - relying only on onEngineStop to re-fit was
    // unreliable for these small subgraphs, so re-fit explicitly here too.
    useEffect(() => {
        if (fgRef.current && data.nodes.length) {
            fgRef.current.d3Force('link')?.distance(160);
            fgRef.current.d3ReheatSimulation();
            const timer = setTimeout(() => fgRef.current?.zoomToFit(400, 60), 120);
            return () => clearTimeout(timer);
        }
    }, [data]);

    function getImage(url: string): HTMLImageElement {
        if (!imageCache.current[url]) {
            const img = new Image();
            img.src = url;
            img.onload = () => fgRef.current?.refresh();
            imageCache.current[url] = img;
        }
        return imageCache.current[url];
    }

    return (
        <>
            <h1>Relations</h1>
            <p className="subtitle">
                Cats and food, drawn as an actual graph (same data as the Neo4j Browser) — fetched live from{' '}
                <a href="/api/graph">/api/graph</a>.
            </p>

            <div className="legend">
                <button className={filterType === '' ? 'active' : ''} onClick={() => setSearchParams({})}>All</button>
                {(Object.entries(LABELS) as [RelationType, string][]).map(([type, label]) => (
                    <button
                        key={type}
                        className={filterType === type ? 'active' : ''}
                        onClick={() => setSearchParams({ type })}
                    >
                        <span className="swatch" style={{ background: EDGE_COLOR[type] }}></span>
                        {label}
                    </button>
                ))}
            </div>

            <div className="graph-container" ref={containerRef}>
                {graph && (
                    <ForceGraph2D
                        ref={fgRef}
                        graphData={data}
                        nodeCanvasObject={(node: RNode, ctx, globalScale) => {
                            const radius = node.group === 'food' ? FOOD_RADIUS : CAT_RADIUS;
                            const x = node.x ?? 0;
                            const y = node.y ?? 0;

                            if (node.group === 'cat' && node.image) {
                                const img = getImage(node.image);
                                ctx.save();
                                ctx.beginPath();
                                ctx.arc(x, y, radius, 0, 2 * Math.PI, false);
                                ctx.closePath();
                                ctx.clip();
                                if (img.complete && img.naturalWidth > 0) {
                                    ctx.drawImage(img, x - radius, y - radius, radius * 2, radius * 2);
                                } else {
                                    ctx.fillStyle = '#4f46e5';
                                    ctx.fill();
                                }
                                ctx.restore();

                                ctx.beginPath();
                                ctx.arc(x, y, radius, 0, 2 * Math.PI, false);
                                ctx.lineWidth = 2 / globalScale;
                                ctx.strokeStyle = '#312e81';
                                ctx.stroke();
                            } else {
                                ctx.beginPath();
                                ctx.arc(x, y, radius, 0, 2 * Math.PI, false);
                                ctx.fillStyle = '#fef3c7';
                                ctx.fill();
                                ctx.lineWidth = 1.5 / globalScale;
                                ctx.strokeStyle = '#d97706';
                                ctx.stroke();
                            }

                            const fontSize = 12 / globalScale;
                            ctx.font = `600 ${fontSize}px sans-serif`;
                            ctx.textAlign = 'center';
                            ctx.textBaseline = 'top';
                            ctx.fillStyle = '#1f2937';
                            ctx.fillText(node.label, x, y + radius + 2);
                        }}
                        nodeCanvasObjectMode={() => 'replace'}
                        nodeRelSize={1}
                        nodeVal={(n: RNode) => (n.group === 'food' ? FOOD_RADIUS : CAT_RADIUS) ** 2}
                        nodePointerAreaPaint={(node: RNode, color, ctx) => {
                            const radius = (node.group === 'food' ? FOOD_RADIUS : CAT_RADIUS) + 4;
                            ctx.fillStyle = color;
                            ctx.beginPath();
                            ctx.arc(node.x ?? 0, node.y ?? 0, radius, 0, 2 * Math.PI, false);
                            ctx.fill();
                        }}
                        linkColor={(l: RLink) => EDGE_COLOR[l.type] || '#999'}
                        linkLabel="label"
                        linkCurvature="curvature"
                        linkDirectionalArrowLength={(l: RLink) => (l.type === 'parent' || l.type === 'food' ? 10 : 0)}
                        linkDirectionalArrowRelPos={1}
                        linkWidth={2}
                        linkCanvasObjectMode={() => 'after'}
                        linkCanvasObject={(link: RLink, ctx, globalScale) => {
                            const source = link.source as RNode;
                            const target = link.target as RNode;
                            if (typeof source !== 'object' || typeof target !== 'object') return;
                            if (source.x == null || target.x == null || source.y == null || target.y == null) return;

                            // Follow the curve (quadratic Bezier through the same control
                            // point force-graph itself uses for `curvature`), not the
                            // straight-line midpoint, so the label sits on the actual line.
                            const dx = target.x - source.x;
                            const dy = target.y - source.y;
                            const dist = Math.hypot(dx, dy) || 1;
                            const curvature = link.curvature || 0;
                            const ctrlX = (source.x + target.x) / 2 - (dy / dist) * curvature * dist;
                            const ctrlY = (source.y + target.y) / 2 + (dx / dist) * curvature * dist;
                            const midX = source.x * 0.25 + ctrlX * 0.5 + target.x * 0.25;
                            const midY = source.y * 0.25 + ctrlY * 0.5 + target.y * 0.25;

                            const fontSize = 10 / globalScale;
                            ctx.font = `600 ${fontSize}px sans-serif`;
                            const textWidth = ctx.measureText(link.label).width;
                            const pad = 3 / globalScale;

                            ctx.fillStyle = 'rgba(255, 255, 255, 0.9)';
                            ctx.fillRect(
                                midX - textWidth / 2 - pad,
                                midY - fontSize / 2 - pad,
                                textWidth + pad * 2,
                                fontSize + pad * 2
                            );

                            ctx.textAlign = 'center';
                            ctx.textBaseline = 'middle';
                            ctx.fillStyle = EDGE_COLOR[link.type] || '#374151';
                            ctx.fillText(link.label, midX, midY);
                        }}
                        onEngineStop={() => fgRef.current?.zoomToFit(400, 60)}
                        width={size.width}
                        height={size.height}
                    />
                )}
            </div>
        </>
    );
}
