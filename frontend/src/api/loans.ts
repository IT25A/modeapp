import { getAuthHeaders } from "./auth";

const API_URL = "/api/loans";

export type LoanStatus =
    | "PENDING"
    | "ACTIVE"
    | "REJECTED"
    | "RETURNED"
    | "CANCELLED";

export interface LoanRequest {
    id: number;
    itemId: number;
    itemName: string;
    requesterId: number;
    requesterUsername: string;
    ownerId: number;
    ownerUsername: string;
    status: LoanStatus;
    requestedUntil: string;
    createdAt: string;
    acceptedAt: string | null;
    returnedAt: string | null;
}

// Eingehende Ausleihanfragen
export async function getReceivedLoans(): Promise<LoanRequest[]> {

    const response = await fetch(`${API_URL}/received`, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Ausleihanfragen konnten nicht geladen werden.");
    }

    return response.json();
}

// Eigene Ausleihanfragen
export async function getSentLoans(): Promise<LoanRequest[]> {

    const response = await fetch(`${API_URL}/sent`, {
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Deine Ausleihen konnten nicht geladen werden.");
    }

    return response.json();
}

// Ausleihe anfragen
export async function createLoanRequest(
    itemId: number,
    requestedUntil: string
): Promise<LoanRequest> {

    const response = await fetch(API_URL, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            ...getAuthHeaders()
        },
        body: JSON.stringify({
            itemId,
            requestedUntil
        })
    });

    if (!response.ok) {
        throw new Error("Ausleihe konnte nicht angefragt werden.");
    }

    return response.json();
}

// Ausleihe annehmen
export async function acceptLoan(
    id: number
): Promise<LoanRequest> {

    const response = await fetch(`${API_URL}/${id}/accept`, {
        method: "PATCH",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Ausleihe konnte nicht angenommen werden.");
    }

    return response.json();
}

// Ausleihe ablehnen
export async function rejectLoan(
    id: number
): Promise<LoanRequest> {

    const response = await fetch(`${API_URL}/${id}/reject`, {
        method: "PATCH",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Ausleihe konnte nicht abgelehnt werden.");
    }

    return response.json();
}

// Rückgabe bestätigen
export async function returnLoan(
    id: number
): Promise<LoanRequest> {

    const response = await fetch(`${API_URL}/${id}/return`, {
        method: "PATCH",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Rückgabe konnte nicht bestätigt werden.");
    }

    return response.json();
}

// Eigene Anfrage stornieren
export async function cancelLoan(
    id: number
): Promise<LoanRequest> {

    const response = await fetch(`${API_URL}/${id}/cancel`, {
        method: "PATCH",
        headers: getAuthHeaders()
    });

    if (!response.ok) {
        throw new Error("Anfrage konnte nicht storniert werden.");
    }

    return response.json();
}