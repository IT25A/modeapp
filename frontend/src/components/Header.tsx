/**
 * Header-Komponente der Anwendung.
 *
 * Stellt die Navigation zu den verschiedenen Bereichen der Anwendung
 * sowie Einstellungen für das Erscheinungsbild und die Abmeldung bereit.
 * Unterstützt die Themes Hell, Dunkel und System.
 */

import { useEffect, useRef, useState } from "react";

interface HeaderProps {
    onLogout: () => void;
}

/**
 * Rendert den Navigationsbereich mit Einstellungen und Abmeldefunktion.
 *
 * @param onLogout Callback zum Abmelden des Benutzers
 * @returns Header mit Navigation und Einstellungsmenü
 */
export default function Header({ onLogout }: HeaderProps) {
    const [theme, setTheme] = useState(
        () => localStorage.getItem("theme") || "system"
    );

    const [settingsOpen, setSettingsOpen] = useState(false);

    const settingsRef = useRef<HTMLDivElement | null>(null);

    // Wendet das ausgewählte Theme an und speichert die Einstellung.
    useEffect(() => {
        const mediaQuery = window.matchMedia(
            "(prefers-color-scheme: dark)"
        );

        const applyTheme = () => {
            const activeTheme =
                theme === "system"
                    ? (mediaQuery.matches ? "dark" : "light")
                    : theme;

            document.documentElement.setAttribute(
                "data-theme",
                activeTheme
            );
        };

        applyTheme();
        localStorage.setItem("theme", theme);

        if (theme === "system") {
            mediaQuery.addEventListener("change", applyTheme);
        }

        return () => {
            mediaQuery.removeEventListener("change", applyTheme);
        };
    }, [theme]);

    // Schließt das Einstellungsmenü bei Klick außerhalb oder Escape.
    useEffect(() => {
        const handleClickOutside = (event: MouseEvent) => {
            if (
                settingsRef.current &&
                !settingsRef.current.contains(event.target as Node)
            ) {
                setSettingsOpen(false);
            }
        };

        const handleEscape = (event: KeyboardEvent) => {
            if (event.key === "Escape") {
                setSettingsOpen(false);
            }
        };

        document.addEventListener("mousedown", handleClickOutside);
        document.addEventListener("keydown", handleEscape);

        return () => {
            document.removeEventListener("mousedown", handleClickOutside);
            document.removeEventListener("keydown", handleEscape);
        };
    }, []);

    return (
        <header>
            <nav className="navbar">
                {/* Logo */}
                <div className="navbar-logo">
                    Modeapp
                </div>

                {/* Navigation */}
                <div className="navlinks">
                    <ul>
                        <li>
                            <a href="#/">Home</a>
                        </li>

                        <li>
                            <a href="#/mein-kleiderschrank">
                                Mein Kleiderschrank
                            </a>
                        </li>

                        <li>
                            <a href="#/outfit-vorschlaege">
                                Vorschläge für Outfits
                            </a>
                        </li>

                        <li>
                            <a href="#/meine-kombinationen">
                                gespeicherte Vorschläge
                            </a>
                        </li>

                        <li>
                            <a href="#/eigene-kombination">
                                eigene Kombi hinterlegen
                            </a>
                        </li>

                        <li>
                            <a href="#/ausleihen">
                                Ausleihen
                            </a>
                        </li>

                        <li>
                            <a href="#/freunde">
                                Freunde
                            </a>
                        </li>

                        <li>
                            <a href="#/spiegel">
                                Spiegel
                            </a>
                        </li>
                    </ul>
                </div>

                {/* Einstellungen */}
                <div className="settings-container" ref={settingsRef}>
                    {/* Zahnrad-Button */}
                    <button
                        type="button"
                        className="settings-button"
                        onClick={() => setSettingsOpen(!settingsOpen)}
                        aria-label="Einstellungen"
                        aria-expanded={settingsOpen}
                        title="Einstellungen"
                    >
                        ⚙️
                    </button>

                    {/* Einstellungsmenü */}
                    {settingsOpen && (
                        <div className="settings-card">
                            <div className="settings-card-header">
                                <h3>Einstellungen</h3>
                            </div>

                            <div className="settings-divider"></div>

                            <div className="settings-section">
                                <label htmlFor="theme-select">
                                    Theme
                                </label>

                                <select
                                    id="theme-select"
                                    value={theme}
                                    onChange={(e) => {
                                        setTheme(e.target.value);
                                        setSettingsOpen(false);
                                    }}
                                >
                                    <option value="system">
                                        System
                                    </option>

                                    <option value="light">
                                        Hell
                                    </option>

                                    <option value="dark">
                                        Dunkel
                                    </option>
                                </select>
                            </div>

                            <div className="settings-divider"></div>

                            <div className="settings-section">
                                <button
                                    type="button"
                                    className="settings-logout-button"
                                    onClick={() => {
                                        setSettingsOpen(false);
                                        onLogout();
                                    }}
                                >
                                    <span>↪</span>
                                    Abmelden
                                </button>
                            </div>
                        </div>
                    )}
                </div>
            </nav>
        </header>
    );
}