
let authorizationHeader: string | null = null;

// Zugangsdaten nach erfolgreichem Login im Arbeitsspeicher merken
export function setCredentials(email: string, password: string) {
    authorizationHeader = `Basic ${btoa(`${email}:${password}`)}`;
}

// Zugangsdaten beim Logout löschen
export function clearCredentials() {
    authorizationHeader = null;
}

// Header für geschützte Backend-Anfragen
export function getAuthHeaders(): HeadersInit {
    if (!authorizationHeader) {
        throw new Error("Du bist nicht angemeldet.");
    }

    return {
        Authorization: authorizationHeader
    };
}

// Prüfen, ob die Zugangsdaten gültig sind
export async function login(email: string, password: string) {
    const header = `Basic ${btoa(`${email}:${password}`)}`;

    const response = await fetch("/api/users/me", {
        headers: {
            Authorization: header
        }
    });

    if (!response.ok) {
        throw new Error("E-Mail oder Passwort ist falsch.");
    }

    authorizationHeader = header;
}
