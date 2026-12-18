
import { useState } from "react";
import type { FormEvent } from "react";
import { login } from "../api/auth";

interface AuthPageProps {
    onLogin: () => void;
}

export default function AuthPage({ onLogin }: AuthPageProps) {
    const [isRegister, setIsRegister] = useState(false);

    const [username, setUsername] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");

    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);

    function changeMode(register: boolean) {
        setIsRegister(register);
        setError(null);
    }

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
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
                        username: username.trim(),
                        email: email.trim(),
                        password
                    })
                });

                if (response.status === 409) {
                    throw new Error("Diese E-Mail-Adresse ist bereits registriert.");
                }

                if (!response.ok) {
                    throw new Error("Die Registrierung ist fehlgeschlagen.");
                }
            }

            await login(email.trim(), password);

            // Erst nach erfolgreichem Login die App freischalten.
            onLogin();

            window.location.hash = "#/";

        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Es ist ein unerwarteter Fehler aufgetreten."
            );
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="auth-page">
            <h1>Willkommen bei Modeapp</h1>

            <div className="auth-tabs">
                <button
                    type="button"
                    disabled={loading}
                    onClick={() => changeMode(false)}
                >
                    Anmelden
                </button>

                <button
                    type="button"
                    disabled={loading}
                    onClick={() => changeMode(true)}
                >
                    Registrieren
                </button>
            </div>

            <form className="auth-form" onSubmit={handleSubmit}>
                {isRegister && (
                    <label>
                        Benutzername

                        <input
                            type="text"
                            value={username}
                            onChange={event => setUsername(event.target.value)}
                            minLength={3}
                            maxLength={50}
                            autoComplete="username"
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
                        autoComplete="email"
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
                        autoComplete={isRegister ? "new-password" : "current-password"}
                        required
                    />
                </label>

                {error && (
                    <p className="error-message" role="alert">
                        {error}
                    </p>
                )}

                <button type="submit" disabled={loading}>
                    {loading
                        ? "Bitte warten..."
                        : isRegister
                            ? "Registrieren"
                            : "Anmelden"}
                </button>
            </form>
        </div>
    );
}
