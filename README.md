# Cats & Food Ontology — Neo4j + PostgreSQL + Spring Boot + React Demo

A graph of 4 cats and a SKOS-style food ontology in Neo4j, a daily feeding
log in PostgreSQL, and **two independent frontends** — server-rendered
Thymeleaf and a React SPA — talking to the same Spring Boot REST API. Both
frontends require a researcher login and show a live-updating feeding
notification panel.

## Architecture

```
                 Spring Boot backend (Thymeleaf pages + REST API, same app)
                              │ REST (/api/**) + SSE (/api/notifications/stream)
              ┌───────────────┴───────────────┐
   Thymeleaf pages, :8082              React SPA (frontend/), :5174
```

Both frontends are full alternatives — same 4 pages (Cats, Food, Relations,
Feeding), same data, same endpoints. `/api/**` is reverse-proxied by both
(Vite dev, nginx in prod), so no CORS is needed at runtime.

## Backend layout

```
backend/src/main/java/com/cats/demo/
├── controller/api/    REST (CatApiController, AuthApiController, NotificationApiController, ...)
├── controller/view/   Thymeleaf (CatViewController, LoginViewController, FeedingFormController, ...)
├── entity/ dto/ record/ mapping/
├── service/ repository/ schedule/ config/ exception/
```

## Data model

- **Cats** (Neo4j): Bax & Alisa are parents of Sue & Shue (`IS_PARENT`); Sue
  & Shue are sisters (`IS_SISTER`); all 4 play together in a cycle
  (`PLAYS_WITH`); each eats one food (`EATS`).
- **Food ontology** (Neo4j, SKOS `BROADER`): `Food → Meat/Fish → Chicken,
  Beef, Tuna, Salmon`.
- **Feeding log** (Postgres): one row per cat per day, 29 days seeded +
  today left empty, joined against `food_price` for cost.
- **Supply chain** (Postgres): 3 suppliers quoting daily prices, used for
  "cheapest cat food today".
- **Researchers** (Postgres): the 2 login accounts (see Authentication).
- **Audit log** (Postgres): one row per researcher action (currently just
  "recorded a feeding") — see Audit logging.
- **Schema**: Liquibase owns all 5 Postgres tables
  (`backend/src/main/resources/db/changelog/`), applied on every startup;
  Hibernate runs in `validate` mode only, it no longer creates/alters tables.

## Authentication

Both frontends require logging in as one of 2 seeded researchers before
showing any data:

| Username | Password | Name |
|---|---|---|
| `Researcher1` | from `RESEARCHER1_PASSWORD` in `.env` | Mia Carter |
| `Researcher2` | from `RESEARCHER2_PASSWORD` in `.env` | Tom Kwirck |

- Passwords are BCrypt-hashed before storage (`PasswordEncoderConfig`),
  never stored or logged in plain text.
- `POST /api/auth/login` issues a JWT (`JwtService`, secret from
  `JWT_SECRET`). React keeps it in `localStorage` and sends
  `Authorization: Bearer`; Thymeleaf keeps the same JWT in an HttpOnly
  cookie (`LoginViewController` + `LoginInterceptor`) instead.
- `POST /api/feeding` requires a valid token - the same login gate also
  identifies *who* recorded a feeding, for the audit log below.

## Feeding notification panel

A right-side panel reports which cats have/haven't eaten in the last 24
hours (read as "today", since `feeding_entry.feeding_date` has no time
component). It's one Thymeleaf fragment
(`fragments/notification-panel.html`), rendered two ways so there's a
single source of truth for its wording/layout:

- The 4 Thymeleaf pages `th:replace` it directly.
- `NotificationApiController` renders the same fragment to an HTML string
  for React, which fetches and drops it into the DOM as-is rather than
  reimplementing the markup in JSX.

Wording comes from `notification/feeding-summary-template.properties`
(`{name}`/`{date}`/`{cat}`/`{food}`/`{grams}` placeholders) - not hardcoded
in Java.

**Live updates, no polling**: a Postgres trigger (`feeding_entry_notify`,
see `FeedingNotifyTriggerSeeder`) fires `pg_notify` on every insert into
`feeding_entry`, regardless of which code path wrote it (API, Thymeleaf
form, or the scheduled CSV watcher). `PostgresFeedingListener` holds a
dedicated `LISTEN` connection (can't share the pooled datasource - `LISTEN`
only has effect for the life of the connection it's issued on) and pushes
each event to connected browsers over Server-Sent Events
(`GET /api/notifications/stream`), which patches just the affected cat in
place instead of re-fetching the whole panel.

## Audit logging

`audit_log` (plain Postgres table, queryable directly via SQL) records one
row per researcher action - currently just "recorded a feeding" - with who,
when, from what IP, and a message built from
`audit/audit-log-template.properties`. Both feeding-recording paths
(`FeedingApiController`, `FeedingFormController`) resolve the researcher
from their JWT and capture the client IP (preferring `X-Forwarded-For`,
since requests arrive via nginx/Vite's proxy) before writing the row.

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
| Neo4j Browser | http://localhost:7475/browser/ (user `neo4j`, password from `.env`, connect with `bolt://` not `neo4j://`) |
| Postgres | localhost:5433 |

## Resilience & ops

- **Retry on startup**: `@Retryable` seeders, since Neo4j/Postgres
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
- Login/notifications: Thymeleaf uses an HttpOnly cookie and server-renders
  the panel on every page load; React uses `localStorage` + an
  `EventSource` for live patches. Same JWT/backend either way.

## Why jOOQ shows up in one place

`FeedingEntryRepository.search(...)` - the one "optional filter" dynamic
query in this codebase (`catName`/`foodName` may each be null) - is backed
by jOOQ instead of JPQL, since jOOQ's typed, composable conditions
(`DSL.noCondition()` for "no filter") read more clearly than the JPQL
`(:param IS NULL OR ...)` pattern it replaces, and
`FEEDING_ENTRY.CAT_NAME` is a generated field checked against the real
schema at compile time. Everywhere else in this codebase, plain Spring Data
method-name queries are already as readable as it gets, so jOOQ isn't used
there. Generated classes come from `db/jooq-schema.sql` (offline codegen,
no live DB needed at build time), not a live database connection.

## Testing & CI

- **Backend**: Mockito unit tests (`mvn test`) across controllers and
  services, including auth and the notification summary logic.
- **Frontend**: Playwright — a locator smoke test + a Page Object Model
  suite, partly running against OpenAPI-sampled mocks.
- **CI**: `Jenkinsfile` runs both on every trigger.
