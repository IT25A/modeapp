import { getAuthHeaders } from "./auth";

export interface SearchUser {
    id: number;
    username: string;
}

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