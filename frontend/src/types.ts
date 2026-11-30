// /api/cats and /api/food use Jackson's @JsonIdentityInfo to break cycles and
// repeated references (PLAYS_WITH/IS_SISTER loop back on themselves; Meat and
// Fish are each referenced by two children). After an entity's first full
// appearance in a given JSON payload, later references to the same id
// collapse to the bare number instead of the full object. Every relationship
// field below reflects that honestly, which is exactly the class of bug this
// conversion is meant to catch at compile time.
export type Ref<T> = T | number;

export interface Cat {
    id: number;
    name: string;
    playsWith: Ref<Cat>[];
    sisters: Ref<Cat>[];
    children: Ref<Cat>[];
    eats: Ref<FoodConcept>[];
}

export interface FoodConcept {
    id: number;
    name: string;
    broader: Ref<FoodConcept> | null;
}

export type RelationType = 'parent' | 'sister' | 'play' | 'food';

export interface GraphNode {
    id: string;
    label: string;
    group: 'cat' | 'food';
    shape: string;
    image?: string;
}

export interface GraphEdge {
    from: string;
    to: string;
    label: string;
    type: RelationType;
}

export interface GraphData {
    nodes: GraphNode[];
    edges: GraphEdge[];
}

export interface DailyFeeding {
    catName: string;
    foodName: string;
    feedingDate: string;
    grams: number;
    pricePerKg: number;
    cost: number;
}

export interface FeedingSearchParams {
    catName?: string;
    foodName?: string;
    from?: string;
    to?: string;
}

export interface RecordFeedingPayload {
    catName: string;
    grams: number;
    feedingDate: string;
}

export interface VersionResponse {
    version: string;
}

export interface CheapestFood {
    foodName: string;
    supplierName: string;
    pricePerKg: number;
    catName: string | null;
}

export interface LoginResponse {
    token: string;
    username: string;
    fullName: string;
}
