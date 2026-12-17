
import type { Item } from "../types/Item";
import type {
    ItemFilters,
    SortCriterion,
    SortDirection
} from "../types/SortAndFilter";

const API_URL = "/api/items";
//read
// Alle Items eines Users laden
export async function getItemsByUser(
    userId: number,
    filters: ItemFilters,
    sortCriterion: SortCriterion | "",
    sortDirection: SortDirection
): Promise<Item[]> {

    const params = new URLSearchParams();

    if (filters.category !== "all") {
        params.set("category", filters.category);
    }

    if (filters.color !== "all") {
        params.set("color", filters.color);
    }

    if (filters.season !== "all") {
        params.set("season", filters.season);
    }

    if (filters.occasion !== "all") {
        params.set("occasion", filters.occasion);
    }

    if (filters.borrowed !== "all") {
        params.set("borrowed", String(filters.borrowed === "yes"));
    }

    if (sortCriterion) {
        params.set("sortBy", sortCriterion);
    }

    params.set("sortDirection", sortDirection);

    const response = await fetch(
        `/api/items/user/${userId}?${params.toString()}`
    );

    if (!response.ok) {
        throw new Error("Items konnten nicht geladen werden.");
    }

    return response.json();
}

// Einzelnes Item laden
export async function getItemById(
    id: number
): Promise<Item> {

    const response = await fetch(`${API_URL}/${id}`);

    if (!response.ok) {
        throw new Error("Item konnte nicht geladen werden.");
    }

    return response.json();
}

// create
export async function createItem(
    item: ItemInput,
    ownerId: number
): Promise<Item> {

    const response = await fetch(
        `${API_URL}?ownerId=${ownerId}`,
        {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(item)
        }
    );

    if (!response.ok) {
        throw new Error("Item konnte nicht erstellt werden.");
    }

    return response.json();
}

// update
export async function updateItem(
    id: number,
    item: ItemInput
): Promise<Item> {

    const response = await fetch(`${API_URL}/${id}`, {
        method: "PUT",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(item)
    });

    if (!response.ok) {
        throw new Error("Item konnte nicht bearbeitet werden.");
    }

    return response.json();
}

// delete
export async function deleteItem(
    id: number
): Promise<void> {

    const response = await fetch(`${API_URL}/${id}`, {
        method: "DELETE"
    });

    if (!response.ok) {
        throw new Error("Item konnte nicht gelöscht werden.");
    }
}

// Daten, die das Frontend an das Backend sendet
export interface ItemInput {
    name: string;
    color: string | null;
    price: number | null;
    description: string | null;
    category: string;
    subCategory: string | null;
    season: string | null;
    occasion: string | null;
}
