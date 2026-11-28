#!/usr/bin/env node
// Fetches the backend's live OpenAPI spec (served by springdoc-openapi, the
// same spec Swagger UI reads at /swagger-ui/index.html) and generates one
// sample JSON mock per GET endpoint, for Playwright's page.route() to serve
// instead of hitting the real backend - see tests/pom/mocked.spec.ts.
//
// Usage: node scripts/generate-openapi-mocks.mjs [specUrl]
//   specUrl defaults to http://localhost:8082/v3/api-docs

import { sample } from 'openapi-sampler';
import { mkdir, writeFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const specUrl = process.argv[2] || process.env.OPENAPI_URL || 'http://localhost:8082/v3/api-docs';
const outDir = path.resolve(__dirname, '..', 'tests', 'mocks');

function pathToFilename(apiPath) {
    return apiPath.replace(/^\/api\//, '').replace(/[{}]/g, '').replace(/\//g, '-') + '.json';
}

async function main() {
    console.log(`Fetching OpenAPI spec from ${specUrl} ...`);
    const res = await fetch(specUrl);
    if (!res.ok) {
        throw new Error(`Failed to fetch OpenAPI spec: ${res.status} ${res.statusText}`);
    }
    const spec = await res.json();

    await mkdir(outDir, { recursive: true });

    let count = 0;
    for (const [apiPath, methods] of Object.entries(spec.paths ?? {})) {
        const getOp = methods.get;
        if (!getOp) continue;

        const ok = getOp.responses?.['200'];
        const content = ok?.content;
        if (!content) continue;

        const mediaType = content['application/json'] || content['*/*'];
        const schema = mediaType?.schema;
        if (!schema) continue;

        // Endpoints that return a raw Map<String, ?> (e.g. /api/graph, /api/version)
        // have no named properties in their schema, since Spring can't infer field
        // names from a generic Map return type - springdoc can only describe them
        // as "object with additionalProperties", so the sample for those is minimal.
        const isGenericMap = schema.type === 'object' && schema.additionalProperties && !schema.properties;

        const sampleData = sample(schema, {}, spec);
        const filename = pathToFilename(apiPath);
        await writeFile(path.join(outDir, filename), JSON.stringify(sampleData, null, 2) + '\n');

        const note = isGenericMap ? '  (generic Map schema - minimal sample, not a real fixture)' : '';
        console.log(`  ${apiPath} -> tests/mocks/${filename}${note}`);
        count++;
    }

    console.log(`\nGenerated ${count} mock file(s) in tests/mocks/`);
}

main().catch((err) => {
    console.error(err);
    process.exit(1);
});
