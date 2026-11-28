# Cats & Food Ontology — Neo4j + PostgreSQL + Spring Boot + React Demo

This is a copy of `ardc-neo4j-demo` (same backend, same data model — see that
project's README for the full Neo4j/Postgres/resilience details) with one
addition: a **separate React SPA** (`frontend/`) that talks to the same REST
API as the Thymeleaf pages, demonstrating the "two frontends, one backend"
pattern rather than embedding React inside Thymeleaf.

## Architecture

```
                 ┌─────────────────────────┐
                 │   Spring Boot backend    │
                 │  (Thymeleaf pages AND    │
                 │   REST API, same app)    │
                 └────────────┬─────────────┘
                              │ REST (/api/**)
              ┌───────────────┴───────────────┐
              │                               │
   Thymeleaf pages (server-rendered)   React SPA (frontend/)
   http://localhost:8082/              http://localhost:5174/
```

Both frontends are full alternatives of each other — same 4 pages (Cats, Food
assortment, Relations, Record feeding), same data, same REST endpoints. The
Thymeleaf pages render server-side; the React pages fetch client-side from
the same API (plus one new endpoint, `POST /api/feeding`, added so React has
a JSON equivalent of the Thymeleaf form's POST).

**No CORS needed at runtime**: in both dev (Vite's `server.proxy`) and
production (nginx's `location /api/`), `/api/**` requests from the frontend
are reverse-proxied to the backend container, so the browser only ever talks
to one origin. A `CorsConfig` is still included in the backend for the case
of running the React dev server directly against a non-proxied backend.

## Running it

```bash
cd cats-neo4j-demo2
cp .env.example .env   # fill in your own passwords; .env is git-ignored
docker compose up --build
```

Starts 4 containers: `neo4j`, `postgres`, `backend`, `frontend`.

| Service | URL |
|---|---|
| **React app** | http://localhost:5174/ |
| Thymeleaf pages (same backend) | http://localhost:8082/ |
| Swagger / OpenAPI UI | http://localhost:8082/swagger-ui/index.html |
| Neo4j Browser | http://localhost:7475 (user `neo4j`, password from `.env`) |
| Postgres | localhost:5433 |

Ports are offset from `ardc-neo4j-demo` (8081/7474/7687/5432) so both projects
can run **simultaneously** without clashing — verified working side by side.

## What's different from the React side

- **Cats & Food pages**: built from `/api/graph` rather than `/api/cats` /
  `/api/food` directly, because those two use `@JsonIdentityInfo` to break
  cycles (`PLAYS_WITH`/`IS_SISTER` loop, and `Meat`/`Fish` are each referenced
  by two children) — after an entity's first full appearance in the JSON,
  later references collapse to a bare numeric id. `/api/graph` is already
  flat, so no resolver was needed there; `FoodPage.jsx` does still include a
  small one for `/api/food`, since that page wants the full category tree
  (`/api/graph` only includes leaf food items).
- **Relations page**: `react-force-graph-2d` instead of `vis-network`. Same
  filtering-by-type dropdown/legend, same edge colors. One real limitation:
  it doesn't render cat photos on nodes the way vis-network's `circularImage`
  shape does — that would need custom canvas drawing, so nodes are plain
  colored circles here.
- **Feeding history**: filtering happens server-side (`GET /api/feeding/search`,
  new endpoint, same `FeedingEntryRepository.search()` the Thymeleaf controller
  uses); sorting and pagination happen client-side in React state, same as
  how the Thymeleaf controller does it in Java.
- Both the Thymeleaf form and the React form call the same `FeedingEntryService`
  under the hood (Thymeleaf via `FeedingFormController`'s POST, React via the
  new `POST /api/feeding` JSON endpoint) — one place food→cat lookups and
  persistence logic live, regardless of which frontend is used.

## Frontend project layout

```
frontend/
├── Dockerfile          # multi-stage: node build -> nginx serve
├── nginx.conf           # serves dist/, proxies /api/** to backend:8080
├── vite.config.js       # dev-server proxy, same /api/** target
├── package.json
└── src/
    ├── main.jsx
    ├── App.jsx          # router + header (pill nav, Relations submenu) + footer
    ├── api.js           # fetch wrappers, always relative (/api/...)
    └── pages/
        ├── CatsPage.jsx
        ├── FoodPage.jsx
        ├── RelationsPage.jsx
        └── FeedingPage.jsx
```

## Everything else

Same Neo4j graph model, Postgres tables, seeders, retry logic, dedicated
error log, staging-folder CSV ingestion, and version/footer mechanism as
`ardc-neo4j-demo` — see that project's `README.md` and `SESSION_LOG.md` for
the full history. This project's own `SESSION_LOG.md` only covers what was
added here.
