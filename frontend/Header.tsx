
import { useEffect, useRef, useState } from "react";

interface HeaderProps {
    onLogout: () => void;
}

export default function Header({ onLogout }: HeaderProps) {

    
    const [theme, setTheme] = useState(
        () => localStorage.getItem("theme") || "system"
    );

    const [settingsOpen, setSettingsOpen] = useState(false);

    const settingsRef = useRef<HTMLDivElement | null>(null);

    // Theme anwenden und speichern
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


    // Dropdown bei Klick außerhalb schließen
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
                            <a href="#">
                                Beratung
                            </a>
                        </li>

                        <li>
                            <a href="#">
                                Freunde adden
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


                    {/* Aufploppende Einstellungskarte */}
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
