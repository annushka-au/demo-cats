import { defineConfig, devices } from '@playwright/test';

// Points at the already-running dockerised frontend (nginx on 5174), which
// proxies /api and /images to the backend the same way it does for real
// users - so these tests exercise the actual deployed container, not a
// separately-spun-up dev server.
export default defineConfig({
    testDir: './tests',
    fullyParallel: true,
    retries: 0,
    reporter: 'list',
    use: {
        baseURL: process.env.BASE_URL || 'http://localhost:5174',
        trace: 'on-first-retry'
    },
    projects: [
        { name: 'chromium', use: { ...devices['Desktop Chrome'] } }
    ]
});
