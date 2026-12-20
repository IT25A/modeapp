/**
 * Modul zur Verwaltung von Freundschaften und Freundschaftsanfragen.
 *
 * Stellt Funktionen zum Laden, Versenden, Annehmen und Ablehnen von
 * Freundschaftsanfragen sowie zum Verwalten bestehender Freundschaften
 * bereit. Die Kommunikation mit dem Backend erfolgt über die Friends-API.
 */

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

/**
 * Lädt alle Freunde des angemeldeten Benutzers.
 *
 * @returns Liste der Freunde
 */
export async function getFriends(): Promise<Friend[]> {
    const response = await fetch(API_URL, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Freunde konnten nicht geladen werden.");
    }

    return response.json();
}

/**
 * Sendet eine Freundschaftsanfrage an einen anderen Benutzer.
 *
 * @param receiverId ID des Empfängers
 * @returns Erstellte Freundschaftsanfrage
 */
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

/**
 * Lädt alle eingehenden Freundschaftsanfragen.
 *
 * @returns Liste der empfangenen Anfragen
 */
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

/**
 * Lädt alle vom angemeldeten Benutzer versendeten Freundschaftsanfragen.
 *
 * @returns Liste der gesendeten Anfragen
 */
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

/**
 * Nimmt eine eingehende Freundschaftsanfrage an.
 *
 * @param id ID der Freundschaftsanfrage
 * @returns Aktualisierte Freundschaftsanfrage
 */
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

/**
 * Lehnt eine eingehende Freundschaftsanfrage ab.
 *
 * @param id ID der Freundschaftsanfrage
 * @returns Aktualisierte Freundschaftsanfrage
 */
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

/**
 * Entfernt einen bestehenden Freund.
 *
 * @param id ID des Freundes
 */
export async function removeFriend(id: number): Promise<void> {
    const response = await fetch(`${API_URL}/${id}`, {
        method: "DELETE",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Freund konnte nicht entfernt werden.");
    }
}

/**
 * Lädt alle Freundschaftsbeziehungen des angemeldeten Benutzers.
 *
 * @returns Liste aller Freundschaftsbeziehungen
 */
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