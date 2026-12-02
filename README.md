# 🐱 Cats & Food Ontology

A small demo app: a graph of 4 cats and their food in **Neo4j**, a daily
feeding log in **PostgreSQL**, and **two frontends** — a server-rendered
Thymeleaf site and a React SPA — both talking to the same Spring Boot API.
Researchers log in to see a live-updating feeding notification panel.

## Quick start

```bash
cp .env.example .env   # fill in your own passwords
docker compose up --build
```

| | |
|---|---|
| **React app** | http://localhost:5174/ |
| **Thymeleaf pages** | http://localhost:8082/ |
| **Neo4j Browser** | http://localhost:7475/browser/ (`bolt://`, not `neo4j://`) |
| **Postgres** | localhost:5433 |
| **API docs** | http://localhost:8082/swagger-ui/index.html |

**Login:** `Researcher1` / password from `.env` (Mia Carter), or
`Researcher2` / password from `.env` (Tom Kwirck).

## What's in it

| Piece | Where |
|---|---|
| Cat graph + food ontology | Neo4j |
| Feeding log, researchers, audit log | PostgreSQL, schema managed by **Liquibase** |
| Login (JWT) | `AuthApiController`, `LoginViewController` |
| Live feeding notifications | Postgres `LISTEN`/`NOTIFY` → Server-Sent Events |
| Two UIs, one API | `backend/` (Thymeleaf + REST) and `frontend/` (React) |

## How it's laid out

```
backend/src/main/java/com/cats/demo/
├── controller/api/    REST endpoints
├── controller/view/   Thymeleaf pages
├── entity/ dto/ record/ mapping/
├── service/ repository/ schedule/ config/
```

Both frontends show the same 4 pages (Cats, Food, Relations, Feeding) and
call the same endpoints — pick whichever you'd rather look at.

## Logging in

Two researchers are seeded on first startup, passwords BCrypt-hashed, never
stored in plain text:

| Username | Name |
|---|---|
| `Researcher1` | Mia Carter |
| `Researcher2` | Tom Kwirck |

Logging in gets you a JWT. React keeps it in `localStorage` and sends it
as a header; Thymeleaf keeps the same token in an HttpOnly cookie instead.
Recording a feeding also requires this login — that's how the audit log
(below) knows who did it.

## The notification panel

A right-side panel shows which cats have eaten today and which haven't.
Both frontends render it from the exact same template
(`fragments/notification-panel.html`), so the wording never drifts between
them — React just fetches the rendered HTML instead of re-building it.

It updates live, with no polling: a Postgres trigger fires on every new
feeding row, a background listener picks it up, and pushes it to open
browser tabs over Server-Sent Events. One cat moves from "not fed" to
"fed" instantly, without reloading the page.

## Audit log

Every recorded feeding is written to a plain `audit_log` table — who did
it, when, from what IP address, in one readable sentence. Query it
directly with SQL; nothing fancy, just a normal table.

## A few implementation notes

- **Schema**: Liquibase owns it (`backend/src/main/resources/db/changelog/`).
  Hibernate only validates — it no longer creates or alters tables.
- **jOOQ** shows up in exactly one place: `FeedingEntryRepository.search()`,
  the one query with optional filters, because jOOQ's typed conditions read
  better there than the JPQL it replaced. Everywhere else, plain Spring
  Data queries are simpler and that's what's used.
- **CSV ingestion**: drop a file in `backend/staging/` and
  `FeedingFileWatcher` picks it up every 10 seconds.
- **Retries on startup**: seeders retry a few times, since the database
  containers can report "healthy" slightly before they actually accept
  connections.

## Testing

- Backend: Mockito unit tests — `cd backend && mvn test`.
- Frontend: Playwright — a smoke test plus a Page Object Model suite.
- CI: `Jenkinsfile` runs both on every push.
