import { useEffect, useState } from 'react';
import { api } from '../api';
import type { FoodConcept, GraphNode } from '../types';

interface ResolvedFood {
    id: number;
    name: string;
    broaderName: string | null;
}

// /api/food also uses @JsonIdentityInfo (Meat is broader-parent of both
// Chicken and Beef, so after the first appearance it's serialized as a bare
// id) - same flattening approach as CatsPage, just simpler since there's no
// cycle, only repeated references.
function resolveFoodList(raw: FoodConcept[]): ResolvedFood[] {
    const byId = new Map<number, FoodConcept>();

    function collect(node: unknown): void {
        if (Array.isArray(node)) {
            node.forEach(collect);
            return;
        }
        if (node && typeof node === 'object' && 'id' in node) {
            const concept = node as FoodConcept;
            if (!byId.has(concept.id)) byId.set(concept.id, concept);
            if (concept.broader && typeof concept.broader === 'object') collect(concept.broader);
        }
    }
    collect(raw);

    return Array.from(byId.values()).map((f) => ({
        id: f.id,
        name: f.name,
        broaderName: typeof f.broader === 'number' ? (byId.get(f.broader)?.name ?? null) : (f.broader?.name ?? null)
    }));
}

export default function FoodPage() {
    const [concepts, setConcepts] = useState<ResolvedFood[]>([]);
    const [foodToCat, setFoodToCat] = useState<Record<string, string>>({});
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        Promise.all([api.food(), api.graph()]).then(([food, graph]) => {
            setConcepts(resolveFoodList(food));
            const nodeById: Record<string, GraphNode> = Object.fromEntries(graph.nodes.map((n) => [n.id, n]));
            const map: Record<string, string> = {};
            graph.edges.filter((e) => e.type === 'food').forEach((e) => {
                const foodLabel = nodeById[e.to]?.label;
                const catLabel = nodeById[e.from]?.label;
                if (foodLabel && catLabel) map[foodLabel] = catLabel;
            });
            setFoodToCat(map);
            setLoading(false);
        });
    }, []);

    if (loading) return <p>Loading…</p>;

    const root = concepts.find((c) => c.broaderName === null);
    const categories = concepts.filter((c) => c.broaderName === root?.name);

    return (
        <>
            <h1>Food Assortment</h1>
            <p className="subtitle">
                SKOS-style broader/narrower ontology: {root?.name} → category → item.
            </p>

            <p className="food-root">{root?.name}</p>
            <ul className="food-categories">
                {categories.map((cat) => (
                    <li key={cat.id} className="food-category">
                        <span className="food-category-name">{cat.name}</span>
                        <ul className="food-items">
                            {concepts.filter((c) => c.broaderName === cat.name).map((item) => (
                                <li key={item.id} className="food-item">
                                    {item.name}
                                    {foodToCat[item.name] && <span className="badge">{foodToCat[item.name]}</span>}
                                </li>
                            ))}
                        </ul>
                    </li>
                ))}
            </ul>

            <p className="subtitle" style={{ marginTop: 'var(--space-6)' }}>
                JSON equivalent: <a href="/api/food">/api/food</a>. Broader-path per item:{' '}
                <code>/api/food/{'{name}'}/broader-path</code>.
            </p>
        </>
    );
}
