-- Not used at runtime (Hibernate's ddl-auto: update owns the real schema).
-- This is purely input for jOOQ's offline DDLDatabase code generator (see
-- backend/pom.xml's jooq-codegen-maven plugin), which needs a schema to
-- read column names/types from without a live database connection at build
-- time - the Docker build stage has no Postgres to connect to.
-- Only the 2 tables FeedingEntrySearchRepositoryImpl actually queries are
-- declared here; keep in sync with entity/FeedingEntry.java and entity/FoodPrice.java.

-- Identifiers are quoted lowercase so jOOQ's DDL parser preserves the exact
-- case Postgres actually uses - unquoted here would get folded to uppercase
-- by the parser's default ANSI rules, producing "FEEDING_ENTRY" at runtime,
-- which doesn't match Hibernate's real (lowercase) table name.
CREATE TABLE "food_price" (
    "food_name" VARCHAR(255) PRIMARY KEY,
    "price_per_kg" NUMERIC(19, 2) NOT NULL
);

CREATE TABLE "feeding_entry" (
    "id" BIGINT PRIMARY KEY,
    "cat_name" VARCHAR(255) NOT NULL,
    "food_name" VARCHAR(255) NOT NULL REFERENCES "food_price"("food_name"),
    "feeding_date" DATE NOT NULL,
    "grams" NUMERIC(19, 2) NOT NULL
);
