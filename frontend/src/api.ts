// Thin fetch wrappers around the same REST API the Thymeleaf pages use.
// Always relative (/api/...) - proxied to the backend by Vite in dev and by
// nginx in the dockerised build, so this file never needs a hostname.
import type {
    Cat,
    FoodConcept,
    GraphData,
    DailyFeeding,
    FeedingSearchParams,
    RecordFeedingPayload,
    VersionResponse,
    CheapestFood,
    LoginResponse
} from './types';
import { authHeader } from './auth';

async function getJson<T>(path: string): Promise<T> {
    const res = await fetch(path);
    if (!res.ok) {
        throw new Error(`${path} -> ${res.status}`);
    }
    return res.json() as Promise<T>;
}

export const api = {
    cats: () => getJson<Cat[]>('/api/cats'),
    food: () => getJson<FoodConcept[]>('/api/food'),
    graph: () => getJson<GraphData>('/api/graph'),
    version: () => getJson<VersionResponse>('/api/version'),

    feedingHistory: (params: Record<string, string> = {}) => {
        const qs = new URLSearchParams(params).toString();
        return getJson<DailyFeeding[]>(`/api/feeding/last-month${qs ? '?' + qs : ''}`);
    },

    feedingSearch: (params: FeedingSearchParams = {}) => {
        const cleaned = Object.fromEntries(
            Object.entries(params).filter(([, v]) => v !== '' && v != null)
        ) as Record<string, string>;
        const qs = new URLSearchParams(cleaned).toString();
        return getJson<DailyFeeding[]>(`/api/feeding/search${qs ? '?' + qs : ''}`);
    },

    recordFeeding: async (payload: RecordFeedingPayload): Promise<void> => {
        const res = await fetch('/api/feeding', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', ...authHeader() },
            body: JSON.stringify(payload)
        });
        if (!res.ok) {
            throw new Error(`POST /api/feeding -> ${res.status}`);
        }
    },

    cheapestToday: () => getJson<CheapestFood>('/api/food-price/cheapest-today'),

    login: async (username: string, password: string): Promise<LoginResponse> => {
        const res = await fetch('/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        if (!res.ok) {
            throw new Error('Invalid username or password');
        }
        return res.json();
    },

    // Server-rendered HTML (fragments/notification-panel.html :: panel) -
    // the same template the Thymeleaf pages use, fetched as markup rather
    // than JSON so both frontends share one source of truth for the panel.
    feedingSummaryHtml: async (): Promise<string> => {
        const res = await fetch('/api/notifications/feeding-summary', { headers: authHeader() });
        if (!res.ok) {
            throw new Error(`/api/notifications/feeding-summary -> ${res.status}`);
        }
        return res.text();
    }
};
