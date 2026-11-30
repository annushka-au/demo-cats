// Session storage for the JWT issued by POST /api/auth/login. The Thymeleaf
// UI keeps the same JWT in an HttpOnly cookie instead - see LoginViewController.
const STORAGE_KEY = 'cats_auth';

export interface Session {
    token: string;
    username: string;
    fullName: string;
}

export function saveSession(session: Session): void {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
}

export function getSession(): Session | null {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as Session) : null;
}

export function clearSession(): void {
    localStorage.removeItem(STORAGE_KEY);
}

export function isAuthenticated(): boolean {
    return getSession() !== null;
}

export function authHeader(): Record<string, string> {
    const session = getSession();
    return session ? { Authorization: `Bearer ${session.token}` } : {};
}
