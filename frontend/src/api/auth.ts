/**
 * Modul zur Verwaltung der Benutzerauthentifizierung im Frontend.
 *
 * Übernimmt die Anmeldung am Backend mithilfe von HTTP Basic
 * Authentication und stellt den Authorization-Header für geschützte
 * Backend-Anfragen bereit.
 *
 * Speichert die Zugangsdaten nach erfolgreicher Anmeldung im
 * localStorage und bietet Funktionen zum Abmelden sowie zum Abrufen
 * und Überprüfen des aktuellen Authentifizierungsstatus.
 */

const AUTH_STORAGE_KEY = "modeapp_auth";

let authorizationHeader: string | null =
    localStorage.getItem(AUTH_STORAGE_KEY);

/**
 * Erstellt den Authorization-Header für HTTP Basic Authentication.
 *
 * @param email E-Mail-Adresse des Benutzers
 * @param password Passwort des Benutzers
 * @returns Kodierter Authorization-Header
 */
function createAuthorizationHeader(
    email: string,
    password: string
): string {
    const credentials = `${email}:${password}`;
    const bytes = new TextEncoder().encode(credentials);

    let binary = "";
    bytes.forEach((byte) => {
        binary += String.fromCharCode(byte);
    });

    return `Basic ${btoa(binary)}`;
}

/**
 * Meldet einen Benutzer beim Backend an und speichert den
 * Authorization-Header bei erfolgreicher Authentifizierung.
 *
 * @param email E-Mail-Adresse des Benutzers
 * @param password Passwort des Benutzers
 * @throws Error bei ungültigen Zugangsdaten oder fehlgeschlagener Anmeldung
 */
export async function login(
    email: string,
    password: string
): Promise<void> {
    const header = createAuthorizationHeader(email, password);

    const response = await fetch("/api/users/me", {
        method: "GET",
        headers: {
            Authorization: header
        }
    });

    if (response.status === 401 || response.status === 403) {
        throw new Error("E-Mail oder Passwort ist falsch.");
    }

    if (!response.ok) {
        throw new Error(
            "Die Anmeldung ist fehlgeschlagen. Bitte versuche es erneut."
        );
    }

    authorizationHeader = header;
    localStorage.setItem(AUTH_STORAGE_KEY, header);
}

/**
 * Meldet den Benutzer ab und entfernt die gespeicherten Zugangsdaten.
 */
export function clearCredentials(): void {
    authorizationHeader = null;
    localStorage.removeItem(AUTH_STORAGE_KEY);
}

/**
 * Gibt den Authorization-Header für geschützte Backend-Anfragen zurück.
 *
 * @returns HTTP-Header mit den Authentifizierungsinformationen
 * @throws Error, wenn kein Benutzer angemeldet ist
 */
export function getAuthHeaders(): HeadersInit {
    if (!authorizationHeader) {
        throw new Error("Du bist nicht angemeldet.");
    }

    return {
        Authorization: authorizationHeader
    };
}

/**
 * Überprüft, ob aktuell ein Benutzer angemeldet ist.
 *
 * @returns true, wenn ein Authorization-Header vorhanden ist
 */
export function isAuthenticated(): boolean {
    return authorizationHeader !== null;
}