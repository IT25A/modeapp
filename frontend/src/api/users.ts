/**
 * Modul zur Suche nach Benutzern.
 *
 * Ermöglicht die Suche nach Benutzern anhand ihres Benutzernamens.
 * Die Suchanfragen werden authentifiziert an die Users-API gesendet.
 */

import { getAuthHeaders } from "./auth";

export interface SearchUser {
    id: number;
    username: string;
}

/**
 * Sucht nach Benutzern anhand ihres Benutzernamens.
 *
 * @param username Gesuchter Benutzername
 * @returns Liste der gefundenen Benutzer
 */
export async function searchUsers(
    username: string
): Promise<SearchUser[]> {
    const params = new URLSearchParams({
        username: username
    });

    const response = await fetch(
        `/api/users/search?${params.toString()}`,
        {
            headers: getAuthHeaders()
        }
    );

    if (!response.ok) {
        throw new Error("Benutzer konnten nicht gesucht werden.");
    }

    return response.json();
}