# Project Q&A Log

A condensed record of the questions that drove this project, start to finish.

---

**Q: Build a Neo4j + Spring Boot (Java 21) Docker demo — 4 cats, backend only.**
A: Spring Boot 3.3 + Spring Data Neo4j, Neo4j 5 in Docker Compose. Bax, Alisa, Sue, Shue with `PLAYS_WITH`/`EATS` relationships and a SKOS-style food ontology.

**Q: Add a PostgreSQL feeding tracker.**
A: New JPA-backed module tracking daily grams/cost per cat, alongside the Neo4j graph.

**Q: Add a Thymeleaf UI.**
A: Server-rendered pages — Cats, Food, Relations, Feeding.

**Q: Add retry logic with exceptions logged to a dedicated file.**
A: `@Retryable` seeders; a separate `application-errors.log` via `GlobalExceptionHandler` + `logback-spring.xml`.

**Q: Add scheduled CSV ingestion from a staging folder.**
A: `FeedingFileWatcher`, a `@Scheduled` poller moving processed/failed files.

**Q: Add pagination, filtering, sorting across tables.**
A: Query-param driven, div-based (not `<table>`) sortable/paginated tables.

**Q: Fix the cat family tree — Bax & Alisa have no siblings; only Sue & Shue are sisters; Bax & Alisa are Sue & Shue's parents.**
A: Corrected the seeder's `IS_PARENT`/`IS_SISTER` relationships.

**Q: How to combine Thymeleaf and React? → chose: separate React SPA, new folder, same backend.**
A: New project, React SPA added alongside Thymeleaf — two frontends, one REST API.

**Q: Real cat photos on the graph, bigger, with edge labels.**
A: Custom canvas node/edge drawing (`react-force-graph-2d`), curved labelled edges.

**Q: Fix graph bugs — off-center, wrong relations, filters not re-fitting.**
A: Explicit pixel sizing, `zoomToFit` on every filter change, node-size alignment.

**Q: Redesign with the best design skills.**
A: Full design system — color/spacing/shadow tokens, Inter font, card-based layout.

**Q: Feeding page layout — chose sidebar form + main history.**
A: Two-column grid layout.

**Q: Convert the React app to TypeScript.**
A: Full `.jsx`→`.tsx` conversion, strict `tsconfig`s, 3 type errors fixed.

**Q: Add OpenAPI/Swagger, generate Playwright mocks from the spec, add locator tests and a separate POM suite.**
A: `generate-openapi-mocks.mjs` samples `/v3/api-docs`; added a smoke test and a Page Object Model suite.

**Q: Add 5 backend mock unit tests.**
A: 5 Mockito-based JUnit tests across controllers/services.

**Q: Set up Jenkins CI/CD.**
A: `Jenkinsfile` (backend `mvn test` in Docker + frontend build); created the job via Jenkins' REST API; fixed a local-checkout security block.

**Q: Remove "ardc" everywhere — use "cats" instead.**
A: Renamed the Java package, project folder, Jenkins job, and docs.

**Q: Restructure the backend into layered packages; rename anything with "Log" in it.**
A: Split into `controller/service/repository/entity/dto/record/mapping/schedule/config`; `FeedingLog`→`FeedingEntry` everywhere, including the DB table.

**Q: Entities should be their own top-level package, not nested under `model`.**
A: Verified against standard conventions, promoted `entity/dto/record/mapping` to top-level.

**Q: Check for security issues before pushing to GitHub.**
A: Scanned all tracked files — no secrets found; flagged one hardcoded password.

**Q: What's best practice for not committing passwords?**
A: Externalized secrets to a git-ignored `.env` + committed `.env.example`.

**Q: Push to GitHub.**
A: Fixed a malformed remote URL, committed, pushed.

**Q: README still said "ardc" and wrongly called this project "a copy."**
A: Rewrote it as a standalone doc.

**Q: Is the UI React or Thymeleaf?**
A: Both — two independent frontends on the same REST API, different ports.

**Q: Thymeleaf should look as good as React.**
A: Ported the React design system into Thymeleaf's CSS; added active-tab nav.

**Q: Split backend controllers into a Thymeleaf subfolder.**
A: `controller/view/` for the 4 Thymeleaf controllers.

**Q: Where should the React-facing controllers go?**
A: There's no "React" folder — they're the generic API; moved to `controller/api/`.

**Q: Improve the API controller naming.**
A: `CatController`→`CatApiController`, etc., paired with `*ViewController`.

**Q: Does the README match the new structure? Make it shorter.**
A: Cut from 140 to 85 lines; added a backend-layout section.

**Q: Move all code into a standalone folder outside Documents, visible in Finder's sidebar.**
A: Moved to `~/Code/cats-neo4j-demo2`; updated Jenkins; Finder sidebar add stayed manual (macOS dropped the CLI API for it).
