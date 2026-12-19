import { getAuthHeaders } from "./auth";

const API_URL = "/api/friends";

export interface Friend {
    id: number;
    username: string;
}

export interface FriendshipRequest {
    id: number;
    requester: Friend;
    receiver: Friend;
    status: "PENDING" | "ACCEPTED" | "REJECTED";
    createdAt: string;
}

// Alle Freunde laden
export async function getFriends(): Promise<Friend[]> {

    const response = await fetch(API_URL, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Freunde konnten nicht geladen werden.");
    }

    return response.json();
}

// Benutzerfreundschaftsanfrage versenden
export async function sendFriendRequest(
    receiverId: number
): Promise<FriendshipRequest> {

    const response = await fetch(`${API_URL}/requests`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            ...getAuthHeaders()
        },
        body: JSON.stringify({ receiverId })
    });

    if (!response.ok) {
        throw new Error(
            response.status === 409
                ? "Eine Anfrage besteht bereits."
                : "Freundschaftsanfrage konnte nicht versendet werden."
        );
    }

    return response.json();
}

// Eingehende Freundschaftsanfragen
export async function getReceivedFriendRequests():
    Promise<FriendshipRequest[]> {

    const response = await fetch(`${API_URL}/requests/received`, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Anfragen konnten nicht geladen werden.");
    }

    return response.json();
}

// Gesendete Freundschaftsanfragen
export async function getSentFriendRequests():
    Promise<FriendshipRequest[]> {

    const response = await fetch(`${API_URL}/requests/sent`, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Gesendete Anfragen konnten nicht geladen werden.");
    }

    return response.json();
}

// Freundschaftsanfrage annehmen
export async function acceptFriendRequest(
    id: number
): Promise<FriendshipRequest> {

    const response = await fetch(`${API_URL}/requests/${id}/accept`, {
        method: "PATCH",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Anfrage konnte nicht angenommen werden.");
    }

    return response.json();
}

// Freundschaftsanfrage ablehnen
export async function rejectFriendRequest(
    id: number
): Promise<FriendshipRequest> {

    const response = await fetch(`${API_URL}/requests/${id}/reject`, {
        method: "PATCH",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Anfrage konnte nicht abgelehnt werden.");
    }

    return response.json();
}

// Freund entfernen
export async function removeFriend(id: number): Promise<void> {

    const response = await fetch(`${API_URL}/${id}`, {
        method: "DELETE",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Freund konnte nicht entfernt werden.");
    }
}

export async function getFriendships():
    Promise<FriendshipRequest[]> {

    const response = await fetch(`${API_URL}/relationships`, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Freundschaften konnten nicht geladen werden.");
    }

    return response.json();
}