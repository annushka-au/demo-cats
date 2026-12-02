import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';
import { saveSession } from '../auth';

export default function LoginPage() {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    async function submit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();
        setLoading(true);
        setError('');
        try {
            const session = await api.login(username, password);
            saveSession(session);
            navigate('/');
        } catch {
            setError('Invalid username or password.');
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="login-page">
            <main>
            <form className="login-card entry-form" onSubmit={submit}>
                <div className="brand"><span className="emoji">🐱</span>Cats &amp; Food Ontology</div>
                <h1>Researcher login</h1>
                <p className="subtitle">Sign in to see the feeding notification panel.</p>

                {error && <p className="login-error">{error}</p>}

                <label htmlFor="username">Username</label>
                <div className="input-icon-group">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                        <rect x="3" y="5" width="18" height="14" rx="2" />
                        <path d="m3 7 9 6 9-6" />
                    </svg>
                    <input
                        id="username"
                        type="text"
                        placeholder="Insert your login"
                        required
                        autoFocus
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                    />
                </div>

                <label htmlFor="password">Password</label>
                <div className="input-icon-group">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
                        <rect x="5" y="11" width="14" height="10" rx="2" />
                        <path d="M8 11V7a4 4 0 0 1 8 0v4" />
                    </svg>
                    <input
                        id="password"
                        type="password"
                        placeholder="Insert your password"
                        required
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                    />
                </div>

                <button type="submit" disabled={loading} style={{ marginTop: 'var(--space-4)' }}>
                    {loading ? 'Logging in…' : 'Log in'}
                </button>
            </form>
            </main>
        </div>
    );
}
