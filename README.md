# Cats & Food Ontology — Neo4j + PostgreSQL + Spring Boot + React Demo

A graph of 4 cats and a SKOS-style food ontology in Neo4j, a daily feeding
log in PostgreSQL, and **two independent frontends** — server-rendered
Thymeleaf and a React SPA — talking to the same Spring Boot REST API.

## Architecture

```
                 Spring Boot backend (Thymeleaf pages + REST API, same app)
                              │ REST (/api/**)
              ┌───────────────┴───────────────┐
   Thymeleaf pages, :8082              React SPA (frontend/), :5174
```

Both frontends are full alternatives — same 4 pages (Cats, Food, Relations,
Feeding), same data, same endpoints. `/api/**` is reverse-proxied by both
(Vite dev, nginx in prod), so no CORS is needed at runtime.

## Backend layout

```
backend/src/main/java/com/cats/demo/
├── controller/api/    REST (CatApiController, FoodApiController, ...)
├── controller/view/   Thymeleaf (CatViewController, FeedingFormController, ...)
├── entity/ dto/ record/ mapping/
├── service/ repository/ schedule/ config/ exception/
```

## Data model

- **Cats** (Neo4j): Bax & Alisa are parents of Sue & Shue (`IS_PARENT`); Sue
  & Shue are sisters (`IS_SISTER`); all 4 play together in a cycle
  (`PLAYS_WITH`); each eats one food (`EATS`).
- **Food ontology** (Neo4j, SKOS `BROADER`): `Food → Meat/Fish → Chicken,
  Beef, Tuna, Salmon`.
- **Feeding log** (Postgres): one row per cat per day, 30 days, joined
  against `food_price` for cost.
- **Supply chain** (Postgres): 3 suppliers quoting daily prices, used for
  "cheapest cat food today".

## Running it

```bash
cd cats-neo4j-demo2
cp .env.example .env   # fill in your own passwords; .env is git-ignored
docker compose up --build
```

| Service | URL |
|---|---|
| **React app** | http://localhost:5174/ |
| Thymeleaf pages | http://localhost:8082/ |
| Swagger / OpenAPI | http://localhost:8082/swagger-ui/index.html |
| Neo4j Browser | http://localhost:7475 (user `neo4j`, password from `.env`) |
| Postgres | localhost:5433 |

## Resilience & ops

- **Retry on startup**: 3 `@Retryable` seeders, since Neo4j/Postgres
  healthchecks can report healthy before the port actually accepts queries.
- **Dedicated error log**: `ERROR`-level logs → `backend/logs/`, via
  `GlobalExceptionHandler` + `logback-spring.xml`.
- **Scheduled CSV ingestion**: `FeedingFileWatcher` polls `backend/staging/`
  every 10s, records rows via the shared `FeedingEntryService`, moves files
  to `processed/`/`failed/`.
- **Version footer**: `scripts/bump-version.sh` → `VERSION` → packaged
  `version.txt`, read by `AppVersionProvider`.

## React vs Thymeleaf

- React builds Cats/Relations from `/api/graph` (already flat); `/api/cats`
  and `/api/food` use `@JsonIdentityInfo` to break cycles, so repeated
  references collapse to bare ids after first appearance.
- Relations: `react-force-graph-2d` (custom canvas, cat photos, labelled
  edges) vs Thymeleaf's `vis-network`.
- Both forms call the same `FeedingEntryService` — Thymeleaf via
  `FeedingFormController`'s POST, React via `POST /api/feeding`.

## Testing & CI

- **Backend**: 5 Mockito unit tests (`mvn test`).
- **Frontend**: Playwright — a locator smoke test + a Page Object Model
  suite, partly running against OpenAPI-sampled mocks.
- **CI**: `Jenkinsfile` runs both on every trigger.
