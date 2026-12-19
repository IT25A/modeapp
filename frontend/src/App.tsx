
import { useEffect, useState } from "react";

import Header from "./components/Header";
import Home from "./pages/Home.tsx";
import CreateCombination from "./pages/CreateCombination.tsx";
import OutfitSuggestions from "./pages/OutfitSuggestions.tsx";
import SavedCombinations from "./pages/SavedCombinations.tsx";
import Spiegel from "./pages/spiegel.tsx";
import MyItemsPage from "./pages/MyItemsPage";
import AuthPage from "./pages/AuthPage";
import FriendsPage from "./pages/FriendsPage";
import LendingPage from "./pages/LendingPage";

import {
    clearCredentials,
    isAuthenticated
} from "./api/auth";

function App() {
    const [page, setPage] = useState(
        window.location.hash || "#/"
    );

    const [isLoggedIn, setIsLoggedIn] = useState(
        isAuthenticated()
    );

    // Änderungen der URL beobachten.
    useEffect(() => {
        function handleNavigation() {
            setPage(window.location.hash || "#/");
        }

        window.addEventListener("hashchange", handleNavigation);

        return () => {
            window.removeEventListener("hashchange", handleNavigation);
        };
    }, []);

    // Wird nach erfolgreichem Login aufgerufen.
    function handleLogin() {
        setIsLoggedIn(true);
    }

    // Benutzer abmelden.
    function handleLogout() {
        clearCredentials();
        setIsLoggedIn(false);
        window.location.hash = "#/";
    }

    // Ohne Anmeldung keine geschützten Seiten anzeigen.
    if (!isLoggedIn) {
        return <AuthPage onLogin={handleLogin} />;
    }

    return (
        <>
            <Header onLogout={handleLogout} />

            {page === "#/freunde"
                ? <FriendsPage />

                : page === "#/ausleihen"
                    ? <LendingPage />

                    : page === "#/outfit-vorschlaege"
                        ? <OutfitSuggestions />

                        : page === "#/meine-kombinationen"
                            ? <SavedCombinations />

                            : page === "#/eigene-kombination"
                                ? <CreateCombination />

                                : page === "#/spiegel"
                                    ? <Spiegel />

                                    : page === "#/mein-kleiderschrank"
                                        ? <MyItemsPage />

                                        : <Home />
            }
        </>
    );
}

export default App;
