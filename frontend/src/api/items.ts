/**
 * Modul zur Verwaltung von Kleidungsstücken (Items).
 *
 * Stellt Funktionen zum Laden, Filtern, Sortieren, Erstellen, Bearbeiten
 * und Löschen von Items bereit. Ermöglicht außerdem das Laden von Bildern
 * und den Zugriff auf die Kleiderschränke befreundeter Benutzer.
 */

import type { Item } from "../types/Item";
import type {
    ItemFilters,
    SortCriterion,
    SortDirection
} from "../types/SortAndFilter";

import { getAuthHeaders } from "./auth";

const API_URL = "/api/items";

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

/**
 * Lädt die eigenen Items mit den angegebenen Filtern und Sortieroptionen.
 *
 * @param filters Filterkriterien für die Items
 * @param sortCriterion Kriterium für die Sortierung
 * @param sortDirection Sortierrichtung
 * @returns Gefilterte und sortierte Liste der eigenen Items
 */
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

/**
 * Erstellt ein neues Item und überträgt die zugehörigen Daten und Bilder.
 *
 * @param item Daten des zu erstellenden Items
 * @returns Das erstellte Item
 */
export async function createItem(
    item: ItemInput
): Promise<Item> {
    const response = await fetch(API_URL, {
        method: "POST",
        headers: getAuthHeaders(),
        body: createItemFormData(item)
    });

    if (!response.ok) {
        throw new Error("Item konnte nicht erstellt werden.");
    }

    return response.json();
}

/**
 * Bearbeitet ein bestehendes Item.
 *
 * @param id ID des zu bearbeitenden Items
 * @param item Neue Daten des Items
 * @returns Das aktualisierte Item
 */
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
        throw new Error("Item konnte nicht bearbeitet werden.");
    }

    return response.json();
}

/**
 * Lädt das Bild eines Items.
 *
 * @param id ID des Items
 * @returns Bilddaten als Blob
 */
export async function getItemImage(
    id: number
): Promise<Blob> {
    const response = await fetch(`${API_URL}/${id}/image`, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Bild konnte nicht geladen werden.");
    }

    return response.blob();
}

/**
 * Löscht ein bestehendes Item.
 *
 * @param id ID des zu löschenden Items
 */
export async function deleteItem(id: number): Promise<void> {
    const response = await fetch(`${API_URL}/${id}`, {
        method: "DELETE",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Item konnte nicht gelöscht werden.");
    }
}

/**
 * Erstellt die FormData für das Übertragen eines Items inklusive Bild.
 *
 * @param item Zu übertragende Item-Daten
 * @returns FormData mit den vorhandenen Item-Feldern
 */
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

    // Den Löschstatus ausdrücklich an das Backend übertragen.
    formData.append(
        "removeImage",
        String(item.removeImage === true)
    );

    return formData;
}

/**
 * Lädt die Items aus dem Kleiderschrank eines befreundeten Benutzers.
 *
 * @param friendId ID des befreundeten Benutzers
 * @returns Liste der Items des Freundes
 */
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