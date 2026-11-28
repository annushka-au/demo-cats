import { test, expect } from '@playwright/test';
import { CatsPage, FoodPage, RelationsPage, FeedingPage } from './pages';

// Same coverage as tests/smoke.spec.ts, but through Page Objects instead of
// locators written directly in the test - the usual tradeoff: more files and
// indirection, but each page's selectors live in one place (pages.ts) rather
// than being duplicated across every test that touches that page.

test('navigates between all four pages via Page Objects', async ({ page }) => {
    const cats = new CatsPage(page);
    const food = new FoodPage(page);
    const relations = new RelationsPage(page);
    const feeding = new FeedingPage(page);

    await cats.goto();
    await expect(cats.heading).toBeVisible();

    await cats.nav.goToFood();
    await expect(food.heading).toBeVisible();

    await food.nav.goToRelations();
    await expect(relations.heading).toBeVisible();
    await expect(relations.graphContainer).toBeVisible();

    await relations.nav.goToFeeding();
    await expect(feeding.heading).toBeVisible();
});

test('filters the cats table by name via a Page Object', async ({ page }) => {
    const cats = new CatsPage(page);
    await cats.goto();

    await expect(cats.rows()).toHaveCount(5); // header + 4 cats

    await cats.filterByName('Bax');
    await expect(cats.rows()).toHaveCount(2); // header + 1 match
});

test('switches the relations graph filter', async ({ page }) => {
    const relations = new RelationsPage(page);
    await relations.goto();
    await expect(relations.graphContainer).toBeVisible();

    await relations.selectFilter('Sister');
    await expect(page.getByRole('button', { name: 'Sister', exact: true })).toHaveClass(/active/);
});
