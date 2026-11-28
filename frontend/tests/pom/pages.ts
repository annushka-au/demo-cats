import type { Page, Locator } from '@playwright/test';

/** Shared across every page - the pill-nav header. */
export class NavBar {
    constructor(private readonly page: Page) {}

    async goToCats() {
        await this.page.getByRole('link', { name: 'Cats', exact: true }).click();
    }

    async goToFood() {
        await this.page.getByRole('link', { name: 'Food assortment' }).click();
    }

    async goToRelations() {
        await this.page.getByRole('link', { name: 'Relations', exact: true }).click();
    }

    async goToFeeding() {
        await this.page.getByRole('link', { name: 'Record feeding' }).click();
    }
}

export class CatsPage {
    readonly nav: NavBar;
    readonly heading: Locator;
    readonly table: Locator;
    readonly nameFilterInput: Locator;
    readonly applyFilterButton: Locator;

    constructor(private readonly page: Page) {
        this.nav = new NavBar(page);
        this.heading = page.getByRole('heading', { name: 'Cats & Food Ontology' });
        this.table = page.getByRole('table', { name: 'Cats' });
        this.nameFilterInput = page.getByPlaceholder('e.g. Su');
        this.applyFilterButton = page.getByRole('button', { name: 'Apply filter' });
    }

    async goto() {
        await this.page.goto('/');
    }

    async filterByName(name: string) {
        await this.nameFilterInput.fill(name);
        await this.applyFilterButton.click();
    }

    rows(): Locator {
        return this.table.getByRole('row');
    }
}

export class FoodPage {
    readonly nav: NavBar;
    readonly heading: Locator;

    constructor(private readonly page: Page) {
        this.nav = new NavBar(page);
        this.heading = page.getByRole('heading', { name: 'Food Assortment' });
    }

    async goto() {
        await this.page.goto('/food');
    }
}

export class RelationsPage {
    readonly nav: NavBar;
    readonly heading: Locator;
    readonly graphContainer: Locator;

    constructor(private readonly page: Page) {
        this.nav = new NavBar(page);
        this.heading = page.getByRole('heading', { name: 'Relations' });
        this.graphContainer = page.locator('.graph-container');
    }

    async goto() {
        await this.page.goto('/relations');
    }

    async selectFilter(label: 'All' | 'Parent' | 'Sister' | 'Plays with' | 'Eats (food)') {
        await this.page.getByRole('button', { name: label, exact: true }).click();
    }
}

export class FeedingPage {
    readonly nav: NavBar;
    readonly heading: Locator;
    readonly historyTable: Locator;

    constructor(private readonly page: Page) {
        this.nav = new NavBar(page);
        this.heading = page.getByRole('heading', { name: 'Record Feeding' });
        this.historyTable = page.getByRole('table', { name: 'Feeding history' });
    }

    async goto() {
        await this.page.goto('/feeding');
    }

    historyRows(): Locator {
        return this.historyTable.getByRole('row');
    }
}
