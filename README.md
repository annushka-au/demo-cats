# Cats & Food Ontology — Neo4j + PostgreSQL + Spring Boot + React Demo

A small full-stack demo: a graph of 4 cats and a SKOS-style food ontology in
Neo4j, a daily feeding log in PostgreSQL, and **two independent frontends**
(server-rendered Thymeleaf and a React SPA) talking to the same Spring Boot
REST API.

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
the same API (plus one extra endpoint, `POST /api/feeding`, so React has a
JSON equivalent of the Thymeleaf form's POST).

**No CORS needed at runtime**: in both dev (Vite's `server.proxy`) and
production (nginx's `location /api/`), `/api/**` requests from the frontend
are reverse-proxied to the backend container, so the browser only ever talks
to one origin. A `CorsConfig` is still included in the backend for the case
of running the React dev server directly against a non-proxied backend.

## Data model

- **Cats** (`Cat` nodes in Neo4j): Bax and Alisa are the parents of Sue and
  Shue (`IS_PARENT`); Sue and Shue are sisters of each other (`IS_SISTER`,
  the parents have no sister edges); all 4 play with each other in a cycle
  (`PLAYS_WITH`); each cat eats one food (`EATS`).
- **Food ontology** (`FoodConcept` nodes, SKOS-style `BROADER` relationship):
  `Food → Meat/Fish → Chicken, Beef, Tuna, Salmon`.
- **Feeding log** (PostgreSQL): one row per cat per day for the last 30 days,
  joined against a `food_price` table to compute daily cost.
- **Supply chain** (PostgreSQL): 3 suppliers quoting today's price per food,
  used to compute "cheapest cat food today".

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

## Resilience & operations

- **Retry on startup**: the 3 seeders (graph, feeding log, supplier prices)
  are `@Retryable` `CommandLineRunner`s, since Neo4j/Postgres healthchecks
  can report healthy slightly before the port actually accepts connections.
- **Dedicated error log**: every `ERROR`-level log (unhandled exceptions,
  failed retries) is captured separately into `backend/logs/` by
  `logback-spring.xml`, via `GlobalExceptionHandler`.
- **Scheduled CSV ingestion**: `FeedingFileWatcher` polls `backend/staging/`
  every 10s for `*.csv` files (`catName,grams,feedingDate` rows), records
  each row as a feeding entry, then moves the file to `processed/` or
  `failed/`.
- **Version footer**: `scripts/bump-version.sh` bumps the root `VERSION`
  file and copies it into the backend's `version.txt`; `AppVersionProvider`
  reads it and shows it in every page's footer.

## What's different between the two frontends

- **Cats & Food pages**: the React app builds its views from `/api/graph`
  rather than `/api/cats` / `/api/food` directly, because those two use
  `@JsonIdentityInfo` to break cycles (`PLAYS_WITH`/`IS_SISTER` loop, and
  `Meat`/`Fish` are each referenced by two children) — after an entity's
  first full appearance in the JSON, later references collapse to a bare
  numeric id. `/api/graph` is already flat, so no resolver is needed there;
  `FoodPage.tsx` does still include a small one for `/api/food`, since that
  page wants the full category tree (`/api/graph` only includes leaf food
  items).
- **Relations page**: `react-force-graph-2d`, with custom canvas drawing for
  cat photo nodes, labelled edges, and per-type filtering.
- **Feeding history**: filtering happens server-side (`GET /api/feeding/search`,
  same `FeedingEntryRepository.search()` the Thymeleaf controller uses);
  sorting and pagination happen client-side in React state, same as how the
  Thymeleaf controller does it in Java.
- Both the Thymeleaf form and the React form call the same `FeedingEntryService`
  under the hood (Thymeleaf via `FeedingFormController`'s POST, React via the
  `POST /api/feeding` JSON endpoint) — one place food→cat lookups and
  persistence logic live, regardless of which frontend is used.

## Frontend project layout

```
frontend/
├── Dockerfile           # multi-stage: node build -> nginx serve
├── nginx.conf           # serves dist/, proxies /api/** to backend:8080
├── vite.config.ts       # dev-server proxy, same /api/** target
├── package.json
├── tsconfig*.json
├── src/
│   ├── main.tsx
│   ├── App.tsx          # router + header (pill nav, Relations submenu) + footer
│   ├── api.ts           # fetch wrappers, always relative (/api/...)
│   ├── types.ts         # shared TS types, incl. the Ref<T> cycle-safe pattern
│   └── pages/
│       ├── CatsPage.tsx
│       ├── FoodPage.tsx
│       ├── RelationsPage.tsx
│       └── FeedingPage.tsx
├── scripts/
│   └── generate-openapi-mocks.mjs   # builds tests/mocks/*.json from /v3/api-docs
└── tests/
    ├── smoke.spec.ts                # basic locator-click navigation test
    ├── mocks/*.json                 # OpenAPI-sampled fixtures
    └── pom/                         # Page Object Model tests (mocked + real)
```

## Testing & CI

- **Backend**: 5 Mockito unit tests (`mvn test`) covering controllers and
  services.
- **Frontend**: Playwright tests — a simple locator-based smoke test plus a
  Page Object Model suite, one of which runs against mocked API responses
  generated from the live OpenAPI spec.
- **CI**: a `Jenkinsfile` runs both (backend unit tests in a Maven Docker
  container, frontend type-check + build) on every pipeline trigger.
