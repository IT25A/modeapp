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
let authorizationHeader: string | null = null;

// Erstellt den HTTP-Basic-Authorization-Header.
function createAuthorizationHeader(email: string, password: string): string {
    const credentials = `${email}:${password}`;
    const bytes = new TextEncoder().encode(credentials);

    let binary = "";

    bytes.forEach((byte) => {
        binary += String.fromCharCode(byte);
    });

    return `Basic ${btoa(binary)}`;
}

// Anmeldung beim Backend überprüfen.
export async function login(email: string, password: string): Promise<void> {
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
        throw new Error("Die Anmeldung ist fehlgeschlagen. Bitte versuche es erneut.");
    }

    // Erst nach erfolgreicher Prüfung speichern!
    authorizationHeader = header;
}

// Zugangsdaten beim Logout löschen.
export function clearCredentials(): void {
    authorizationHeader = null;
}

// Header für geschützte Backend-Anfragen bereitstellen.
export function getAuthHeaders(): HeadersInit {
    if (!authorizationHeader) {
        throw new Error("Du bist nicht angemeldet.");
    }

    return {
        Authorization: authorizationHeader
    };
}

// Prüfen, ob Zugangsdaten im Arbeitsspeicher vorhanden sind.
export function isAuthenticated(): boolean {
    return authorizationHeader !== null;
}
