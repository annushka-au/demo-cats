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
            <form className="login-card entry-form" onSubmit={submit}>
                <div className="brand"><span className="emoji">🐱</span>Cats &amp; Food Ontology</div>
                <h1>Researcher login</h1>
                <p className="subtitle">Sign in to see the feeding notification panel.</p>

                {error && <p className="login-error">{error}</p>}

                <label htmlFor="username">Username</label>
                <input
                    id="username"
                    type="text"
                    placeholder="Researcher1"
                    required
                    autoFocus
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                />

                <label htmlFor="password">Password</label>
                <input
                    id="password"
                    type="password"
                    required
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                />

                <button type="submit" disabled={loading} style={{ marginTop: 'var(--space-4)' }}>
                    {loading ? 'Logging in…' : 'Log in'}
                </button>
            </form>
        </div>
    );
}
