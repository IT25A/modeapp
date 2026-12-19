/**
 * Modul zur Verwaltung der Benutzerauthentifizierung im Frontend.
 *
 * Übernimmt die Anmeldung am Backend mithilfe von HTTP Basic
 * Authentication. Erstellt den Authorization-Header aus E-Mail-Adresse
 * und Passwort und überprüft die Zugangsdaten über eine geschützte
 * Backend-Anfrage.
 *
 * Speichert den Authorization-Header nach erfolgreicher Anmeldung
 * im Arbeitsspeicher und stellt ihn für weitere geschützte
 * Backend-Anfragen bereit.
 * Bietet außerdem Funktionen zum Abmelden, zum Abrufen der
 * Authentifizierungsinformationen und zum Überprüfen des
 * aktuellen Anmeldestatus.
 */

const AUTH_STORAGE_KEY = "modeapp_auth";

let authorizationHeader: string | null =
    localStorage.getItem(AUTH_STORAGE_KEY);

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

export function clearCredentials(): void {
    authorizationHeader = null;
    localStorage.removeItem(AUTH_STORAGE_KEY);
}

export function getAuthHeaders(): HeadersInit {
    if (!authorizationHeader) {
        throw new Error("Du bist nicht angemeldet.");
    }

    return {
        Authorization: authorizationHeader
    };
}

export function isAuthenticated(): boolean {
    return authorizationHeader !== null;
}
