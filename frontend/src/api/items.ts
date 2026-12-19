
import type { Item } from "../types/Item";
import type {
    ItemFilters,
    SortCriterion,
    SortDirection
} from "../types/SortAndFilter";

import { getAuthHeaders } from "./auth";

const API_URL = "/api/items";



// Eigene Items laden und filtern
export async function getMyItems(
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
        `${API_URL}/mine/filter?${params.toString()}`,
        {
            headers: getAuthHeaders()
        }
    );

    if (!response.ok) {
        throw new Error("Items konnten nicht geladen werden.");
    }

    return response.json();
}

// Einzelnes Item laden
export async function getItemById(id: number): Promise<Item> {
    const response = await fetch(`${API_URL}/${id}`, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Item konnte nicht geladen werden.");
    }

    return response.json();
}

// Neues Item erstellen
export async function createItem(
    item: ItemInput
): Promise<Item> {

    const response = await fetch(API_URL, {
        method: "POST",
        headers: getAuthHeaders(),
        body: createItemFormData(item)
    });

    if (!response.ok) {
        throw new Error(
            "Item konnte nicht erstellt werden."
        );
    }

    return response.json();
}

// Item bearbeiten
export async function updateItem(
    id: number,
    item: ItemInput
): Promise<Item> {

    const response = await fetch(`${API_URL}/${id}`, {
        method: "PUT",
        headers: getAuthHeaders(),
        body: createItemFormData(item)
    });

    if (!response.ok) {
        throw new Error(
            "Item konnte nicht bearbeitet werden."
        );
    }

    return response.json();
}
export async function getItemImage(
    id: number
): Promise<Blob> {

    const response = await fetch(
        `${API_URL}/${id}/image`,
        {
            headers: getAuthHeaders()
        }
    );

    if (!response.ok) {
        throw new Error("Bild konnte nicht geladen werden.");
    }

    return response.blob();
}

// Item löschen
export async function deleteItem(id: number): Promise<void> {
    const response = await fetch(`${API_URL}/${id}`, {
        method: "DELETE",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Item konnte nicht gelöscht werden.");
    }
}

export interface ItemInput {
    name: string;
    color: string | null;
    price: number | null;
    description: string | null;
    category: string | null;
    subCategory: string | null;
    season: string | null;
    occasion: string | null;

    image?: File | null;
    removeImage?: boolean;
}
function createItemFormData(item: ItemInput): FormData {
    const formData = new FormData();

    formData.append("name", item.name);

    if (item.color) formData.append("color", item.color);
    if (item.price !== null) {
        formData.append("price", String(item.price));
    }
    if (item.description) {
        formData.append("description", item.description);
    }
    if (item.category) {
        formData.append("category", item.category);
    }
    if (item.subCategory) {
        formData.append("subCategory", item.subCategory);
    }
    if (item.season) {
        formData.append("season", item.season);
    }
    if (item.occasion) {
        formData.append("occasion", item.occasion);
    }

    if (item.image) {
        formData.append("image", item.image);
    }
    if (item.removeImage) {
        formData.append("removeImage", "true");
    }

    return formData;
}
// Kleiderschrank eines Freundes laden
export async function getFriendItems(
    friendId: number
): Promise<Item[]> {

    const response = await fetch(
        `${API_URL}/friends/${friendId}`,
        {
            headers: getAuthHeaders()
        }
    );

    if (!response.ok) {
        throw new Error(
            "Der Kleiderschrank dieses Freundes konnte nicht geladen werden."
        );
    }

    return response.json();
}