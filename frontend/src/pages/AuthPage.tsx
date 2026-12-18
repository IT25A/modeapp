
import { useState } from "react";
import { login } from "../api/auth";
interface AuthPageProps {
    onLogin: () => void;
}

export default function AuthPage({ onLogin }: AuthPageProps) {    const [isRegister, setIsRegister] = useState(false);

    const [username, setUsername] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");

    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);
    

    async function handleSubmit(event: React.FormEvent) {
        event.preventDefault();
        setError(null);
        setLoading(true);

        try {
            if (isRegister) {
                const response = await fetch("/api/auth/register", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        username,
                        email,
                        password
                    })
                });

                if (!response.ok) {
                    throw new Error("Registrierung fehlgeschlagen.");
                }
            }

            await login(email, password);

            onLogin(); // App mitteilen, dass Login erfolgreich war
            window.location.hash = "#/";

        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Es ist ein Fehler aufgetreten."
            );
        } finally {
            setLoading(false);
        }
    }

    return (
        <main className="auth-page">
            <h1>Willkommen bei Modeapp</h1>

            <div className="auth-tabs">
                <button
                    type="button"
                    onClick={() => setIsRegister(false)}
                >
                    Anmelden
                </button>

                <button
                    type="button"
                    onClick={() => setIsRegister(true)}
                >
                    Registrieren
                </button>
            </div>

            <form onSubmit={handleSubmit}>
                {isRegister && (
                    <label>
                        Benutzername
                        <input
                            value={username}
                            onChange={event => setUsername(event.target.value)}
                            minLength={3}
                            maxLength={50}
                            required
                        />
                    </label>
                )}

                <label>
                    E-Mail
                    <input
                        type="email"
                        value={email}
                        onChange={event => setEmail(event.target.value)}
                        required
                    />
                </label>

                <label>
                    Passwort
                    <input
                        type="password"
                        value={password}
                        onChange={event => setPassword(event.target.value)}
                        minLength={8}
                        maxLength={100}
                        required
                    />
                </label>

                {error && <p className="error-message">{error}</p>}

                <button type="submit" disabled={loading}>
                    {loading
                        ? "Bitte warten..."
                        : isRegister
                            ? "Registrieren"
                            : "Anmelden"}
                </button>
            </form>
        </main>
    );
}
