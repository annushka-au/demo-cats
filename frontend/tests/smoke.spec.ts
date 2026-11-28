import { test, expect } from '@playwright/test';

// Simple, direct-locator style (no Page Object abstraction) - see
// tests/pom/*.spec.ts for the same app tested through Page Objects instead.

test('navigates between all four pages via the nav bar', async ({ page }) => {
    await page.goto('/');
    await expect(page.getByRole('heading', { name: 'Cats & Food Ontology' })).toBeVisible();

    await page.getByRole('link', { name: 'Food assortment' }).click();
    await expect(page).toHaveURL(/\/food$/);
    await expect(page.getByRole('heading', { name: 'Food Assortment' })).toBeVisible();

    await page.getByRole('link', { name: 'Relations', exact: true }).click();
    await expect(page).toHaveURL(/\/relations$/);
    await expect(page.getByRole('heading', { name: 'Relations' })).toBeVisible();

    await page.getByRole('link', { name: 'Record feeding' }).click();
    await expect(page).toHaveURL(/\/feeding$/);
    await expect(page.getByRole('heading', { name: 'Record Feeding' })).toBeVisible();
});

test('filters the cats table by name', async ({ page }) => {
    await page.goto('/');
    const table = page.getByRole('table', { name: 'Cats' });
    await expect(table.getByRole('row')).toHaveCount(5); // header + 4 cats

    await page.getByPlaceholder('e.g. Su').fill('Sue');
    await page.getByRole('button', { name: 'Apply filter' }).click();

    await expect(table.getByRole('row')).toHaveCount(2); // header + 1 match
    await expect(table.getByRole('cell').filter({ hasText: 'Sue' })).toBeVisible();
});
