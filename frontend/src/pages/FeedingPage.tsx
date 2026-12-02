import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { api } from '../api';
import type { DailyFeeding } from '../types';

type SortField = 'feedingDate' | 'catName' | 'foodName' | 'grams' | 'cost';

const COLUMNS: { field: SortField; label: string }[] = [
    { field: 'feedingDate', label: 'Date' },
    { field: 'catName', label: 'Cat' },
    { field: 'foodName', label: 'Food' },
    { field: 'grams', label: 'Grams' },
    { field: 'cost', label: 'Cost' }
];

export default function FeedingPage() {
    const [catNames, setCatNames] = useState<string[]>([]);
    const [foodNames, setFoodNames] = useState<string[]>([]);
    const [today] = useState(new Date().toISOString().slice(0, 10));

    const [formCat, setFormCat] = useState('');
    const [formGrams, setFormGrams] = useState('');
    const [formDate, setFormDate] = useState(today);
    const [saving, setSaving] = useState(false);

    const [rows, setRows] = useState<DailyFeeding[]>([]);
    const [catFilter, setCatFilter] = useState('');
    const [foodFilter, setFoodFilter] = useState('');
    const [from, setFrom] = useState('');
    const [to, setTo] = useState('');
    const [sort, setSort] = useState<SortField>('feedingDate');
    const [dir, setDir] = useState<'asc' | 'desc'>('desc');
    const [page, setPage] = useState(0);
    const [size, setSize] = useState(10);

    function loadNames() {
        api.graph().then((g) => {
            setCatNames(g.nodes.filter((n) => n.group === 'cat').map((n) => n.label).sort());
            setFoodNames(g.nodes.filter((n) => n.group === 'food').map((n) => n.label).sort());
        });
    }

    function loadHistory(cf = catFilter, ff = foodFilter, f = from, t = to) {
        api.feedingSearch({ catName: cf, foodName: ff, from: f, to: t }).then(setRows);
    }

    useEffect(() => {
        loadNames();
        loadHistory();
        if (catNames.length === 0) setFormCat('');
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    useEffect(() => {
        if (!formCat && catNames.length > 0) setFormCat(catNames[0]);
    }, [catNames, formCat]);

    async function submit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setSaving(true);
        try {
            await api.recordFeeding({ catName: formCat, grams: Number(formGrams), feedingDate: formDate });
            setFormGrams('');
            loadHistory();
        } finally {
            setSaving(false);
        }
    }

    function toggleSort(field: SortField) {
        if (sort === field) {
            setDir(dir === 'asc' ? 'desc' : 'asc');
        } else {
            setSort(field);
            setDir('asc');
        }
        setPage(0);
    }

    const sorted = useMemo(() => {
        const copy = [...rows];
        copy.sort((a, b) => {
            const av = a[sort];
            const bv = b[sort];
            const cmp = typeof av === 'number' && typeof bv === 'number' ? av - bv : String(av).localeCompare(String(bv));
            return dir === 'asc' ? cmp : -cmp;
        });
        return copy;
    }, [rows, sort, dir]);

    const totalPages = Math.max(1, Math.ceil(sorted.length / size));
    const safePage = Math.min(page, totalPages - 1);
    const pageRows = sorted.slice(safePage * size, safePage * size + size);

    const arrow = (field: SortField) => (sort === field ? (dir === 'asc' ? ' ▲' : ' ▼') : '');

    return (
        <>
            <h1>Record Feeding</h1>
            <p className="subtitle">Posted to the same PostgreSQL-backed REST API as the Thymeleaf form (POST /api/feeding).</p>

            <div className="feeding-layout">
                <aside className="feeding-sidebar" aria-label="Record a feeding">
                    <form className="entry-form" onSubmit={submit}>
                        <label>
                            Cat
                            <select value={formCat} onChange={(e) => setFormCat(e.target.value)}>
                                {catNames.map((n) => <option key={n} value={n}>{n}</option>)}
                            </select>
                        </label>
                        <label>
                            Grams eaten
                            <input type="number" step="0.1" min="0" required value={formGrams} onChange={(e) => setFormGrams(e.target.value)} />
                        </label>
                        <label>
                            Date
                            <input type="date" value={formDate} onChange={(e) => setFormDate(e.target.value)} />
                        </label>
                        <button type="submit" disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
                    </form>
                </aside>

                <section className="feeding-main">
                    <h2 style={{ marginTop: 0 }}>Feeding History</h2>

                    <form
                        className="filter-form"
                        onSubmit={(e) => {
                            e.preventDefault();
                            setPage(0);
                            loadHistory();
                        }}
                    >
                        <label>
                            Cat
                            <select value={catFilter} onChange={(e) => setCatFilter(e.target.value)}>
                                <option value="">All</option>
                                {catNames.map((n) => <option key={n} value={n}>{n}</option>)}
                            </select>
                        </label>
                        <label>
                            Food
                            <select value={foodFilter} onChange={(e) => setFoodFilter(e.target.value)}>
                                <option value="">All</option>
                                {foodNames.map((n) => <option key={n} value={n}>{n}</option>)}
                            </select>
                        </label>
                        <label>
                            From
                            <input type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
                        </label>
                        <label>
                            To
                            <input type="date" value={to} onChange={(e) => setTo(e.target.value)} />
                        </label>
                        <label>
                            Page size
                            <select value={size} onChange={(e) => { setSize(Number(e.target.value)); setPage(0); }}>
                                {[5, 10, 20, 50].map((n) => <option key={n} value={n}>{n}</option>)}
                            </select>
                        </label>
                        <div className="actions">
                            <button type="submit">Apply filters</button>
                            <a href="#" onClick={(e) => { e.preventDefault(); setCatFilter(''); setFoodFilter(''); setFrom(''); setTo(''); setPage(0); loadHistory('', '', '', ''); }}>Reset</a>
                        </div>
                    </form>

                    <div className="data-table" role="table" aria-label="Feeding history">
                        <div className="row header-row" role="row">
                            {COLUMNS.map((col) => (
                                <div className="cell" role="columnheader" key={col.field}>
                                    <a href="#" onClick={(e) => { e.preventDefault(); toggleSort(col.field); }}>
                                        {col.label}{arrow(col.field)}
                                    </a>
                                </div>
                            ))}
                        </div>
                        {pageRows.map((row, i) => (
                            <div className="row" role="row" key={i}>
                                <div className="cell" role="cell">{row.feedingDate}</div>
                                <div className="cell" role="cell">{row.catName}</div>
                                <div className="cell" role="cell">{row.foodName}</div>
                                <div className="cell" role="cell">{row.grams}</div>
                                <div className="cell" role="cell">${row.cost}</div>
                            </div>
                        ))}
                        {pageRows.length === 0 && (
                            <div className="row empty-row" role="row">
                                <div className="cell" role="cell">No feeding entries match these filters.</div>
                            </div>
                        )}
                    </div>

                    <div className="pagination">
                        <button disabled={safePage <= 0} onClick={() => setPage(safePage - 1)}>&laquo; Prev</button>
                        <span>Page {safePage + 1} of {totalPages} ({sorted.length} entries)</span>
                        <button disabled={safePage + 1 >= totalPages} onClick={() => setPage(safePage + 1)}>Next &raquo;</button>
                    </div>
                </section>
            </div>
        </>
    );
}
