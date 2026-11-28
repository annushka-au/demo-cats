import { useEffect, useState, type FormEvent } from 'react';
import { useSearchParams } from 'react-router-dom';
import { api } from '../api';
import type { GraphData } from '../types';

interface CatRow {
    id: string;
    name: string;
    image?: string;
    playsWith: string[];
    sisters: string[];
    children: string[];
    eats: string[];
}

// Built from /api/graph rather than /api/cats, since /api/cats uses
// @JsonIdentityInfo to break cycles (PLAYS_WITH/IS_SISTER loop back on
// themselves) - after the first full cat, later references are bare numeric
// ids. /api/graph is already flat (nodes + edges), so no resolver needed here.
function buildRows(graph: GraphData): CatRow[] {
    const nodeById = Object.fromEntries(graph.nodes.map((n) => [n.id, n]));
    const catNodes = graph.nodes.filter((n) => n.group === 'cat');

    const relatedBy = (catId: string, type: string): string[] =>
        graph.edges
            .filter((e) => e.type === type && e.from === catId)
            .map((e) => nodeById[e.to]?.label)
            .filter((label): label is string => Boolean(label));

    return catNodes.map((cat) => ({
        id: cat.id,
        name: cat.label,
        image: cat.image,
        playsWith: relatedBy(cat.id, 'play'),
        sisters: relatedBy(cat.id, 'sister'),
        children: relatedBy(cat.id, 'parent'),
        eats: relatedBy(cat.id, 'food')
    }));
}

export default function CatsPage() {
    const [rows, setRows] = useState<CatRow[]>([]);
    const [loading, setLoading] = useState(true);
    const [searchParams, setSearchParams] = useSearchParams();

    const nameFilter = searchParams.get('nameFilter') || '';
    const sort = searchParams.get('sort') || 'name';
    const dir = searchParams.get('dir') || 'asc';

    useEffect(() => {
        api.graph().then((g) => {
            setRows(buildRows(g));
            setLoading(false);
        });
    }, []);

    function toggleSort(field: string) {
        const nextDir = sort === field && dir === 'asc' ? 'desc' : 'asc';
        setSearchParams({ nameFilter, sort: field, dir: nextDir });
    }

    let filtered = rows.filter((r) => r.name.toLowerCase().includes(nameFilter.toLowerCase()));
    filtered = [...filtered].sort((a, b) => {
        const av = sort === 'eats' ? (a.eats[0] || '') : a.name;
        const bv = sort === 'eats' ? (b.eats[0] || '') : b.name;
        const cmp = av.localeCompare(bv);
        return dir === 'asc' ? cmp : -cmp;
    });

    const arrow = (field: string) => (sort === field ? (dir === 'asc' ? ' ▲' : ' ▼') : '');

    function handleFilterSubmit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        const data = new FormData(e.currentTarget);
        setSearchParams({ nameFilter: String(data.get('nameFilter') ?? ''), sort, dir });
    }

    return (
        <>
            <h1>Cats &amp; Food Ontology</h1>
            <p className="subtitle">
                React client of the same API the Thymeleaf pages use: <a href="/api/cats">/api/cats</a>, <a href="/api/food">/api/food</a>.
            </p>

            <form className="filter-form" onSubmit={handleFilterSubmit}>
                <label>
                    Name contains
                    <input type="text" name="nameFilter" defaultValue={nameFilter} placeholder="e.g. Su" />
                </label>
                <div className="actions">
                    <button type="submit">Apply filter</button>
                    <a href="/">Reset</a>
                </div>
            </form>

            {loading ? (
                <p>Loading…</p>
            ) : (
                <div className="data-table" role="table" aria-label="Cats">
                    <div className="row header-row" role="row">
                        <div className="cell" role="columnheader">
                            <a href="#" onClick={(e) => { e.preventDefault(); toggleSort('name'); }}>Cat{arrow('name')}</a>
                        </div>
                        <div className="cell" role="columnheader">Plays with</div>
                        <div className="cell" role="columnheader">Sisters</div>
                        <div className="cell" role="columnheader">Parent of</div>
                        <div className="cell" role="columnheader">
                            <a href="#" onClick={(e) => { e.preventDefault(); toggleSort('eats'); }}>Eats{arrow('eats')}</a>
                        </div>
                    </div>
                    {filtered.map((cat) => (
                        <div className="row" role="row" key={cat.id}>
                            <div className="cell" role="cell">
                                <img className="avatar" src={cat.image} alt="cat" />
                                {cat.name}
                            </div>
                            <div className="cell" role="cell">
                                {cat.playsWith.map((n) => <span className="badge" key={n}>{n}</span>)}
                            </div>
                            <div className="cell" role="cell">
                                {cat.sisters.map((n) => <span className="badge sister" key={n}>{n}</span>)}
                            </div>
                            <div className="cell" role="cell">
                                {cat.children.map((n) => <span className="badge parent" key={n}>{n}</span>)}
                            </div>
                            <div className="cell" role="cell">
                                {cat.eats.map((n) => <span className="badge food" key={n}>{n}</span>)}
                            </div>
                        </div>
                    ))}
                    {filtered.length === 0 && (
                        <div className="row empty-row" role="row">
                            <div className="cell" role="cell">No cats match this filter.</div>
                        </div>
                    )}
                </div>
            )}
        </>
    );
}
