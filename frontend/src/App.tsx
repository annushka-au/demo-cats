import { BrowserRouter, Routes, Route, NavLink, Navigate, useNavigate } from 'react-router-dom';
import { useEffect, useState, type ReactNode } from 'react';
import { api } from './api';
import { getSession, clearSession, isAuthenticated } from './auth';
import CatsPage from './pages/CatsPage';
import FoodPage from './pages/FoodPage';
import RelationsPage from './pages/RelationsPage';
import FeedingPage from './pages/FeedingPage';
import LoginPage from './pages/LoginPage';
import NotificationPanel from './components/NotificationPanel';

function Header() {
    const navigate = useNavigate();
    const session = getSession();

    function logout() {
        clearSession();
        navigate('/login');
    }

    return (
        <header className="site-header">
            <div className="brand">
                <span className="emoji">🐱</span>
                Cats &amp; Food Ontology
            </div>
            <nav className="pill-nav">
                <NavLink to="/" end className={({ isActive }) => (isActive ? 'active' : '')}>Cats</NavLink>
                <NavLink to="/food" className={({ isActive }) => (isActive ? 'active' : '')}>Food assortment</NavLink>
                <div className="has-submenu">
                    <NavLink to="/relations" className={({ isActive }) => (isActive ? 'active' : '')}>Relations</NavLink>
                    <div className="submenu">
                        <NavLink to="/relations?type=parent">Parent</NavLink>
                        <NavLink to="/relations?type=sister">Sister</NavLink>
                        <NavLink to="/relations?type=play">Plays with</NavLink>
                        <NavLink to="/relations?type=food">Eats (food)</NavLink>
                    </div>
                </div>
                <NavLink to="/feeding" className={({ isActive }) => (isActive ? 'active' : '')}>Record feeding</NavLink>
            </nav>
            {session && (
                <div className="session-info">
                    <span>{session.fullName}</span>
                    <a href="#" onClick={(e) => { e.preventDefault(); logout(); }}>Log out</a>
                </div>
            )}
        </header>
    );
}

function Footer() {
    const [version, setVersion] = useState('…');
    useEffect(() => {
        api.version().then((v) => setVersion(v.version)).catch(() => setVersion('unknown'));
    }, []);
    return (
        <footer className="site-footer">
            <p>Cats &amp; Food Ontology demo — version {version} (React frontend)</p>
        </footer>
    );
}

function RequireAuth({ children }: { children: ReactNode }) {
    if (!isAuthenticated()) {
        return <Navigate to="/login" replace />;
    }
    return <>{children}</>;
}

function MainApp() {
    return (
        <>
            <Header />
            <NotificationPanel />
            <main>
                <Routes>
                    <Route path="/" element={<CatsPage />} />
                    <Route path="/food" element={<FoodPage />} />
                    <Route path="/relations" element={<RelationsPage />} />
                    <Route path="/feeding" element={<FeedingPage />} />
                </Routes>
            </main>
            <Footer />
        </>
    );
}

export default function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/login" element={<LoginPage />} />
                <Route
                    path="/*"
                    element={(
                        <RequireAuth>
                            <MainApp />
                        </RequireAuth>
                    )}
                />
            </Routes>
        </BrowserRouter>
    );
}
