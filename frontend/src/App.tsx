
import { useEffect, useState } from 'react';

import Header from '../Header';
import Home from './pages/Home.tsx';
import CreateCombination from './pages/CreateCombination.tsx';
import OutfitSuggestions from './pages/OutfitSuggestions.tsx';
import SavedCombinations from './pages/SavedCombinations.tsx';
import Spiegel from './pages/spiegel.tsx';
import MyItemsPage from './pages/MyItemsPage';
import AuthPage from './pages/AuthPage';

import { clearCredentials } from './api/auth';

function App() {
    const [page, setPage] = useState(window.location.hash);
    const [isLoggedIn, setIsLoggedIn] = useState(false);

    useEffect(() => {
        function handleNavigation() {
            setPage(window.location.hash);
        }

        window.addEventListener('hashchange', handleNavigation);

        return () => {
            window.removeEventListener('hashchange', handleNavigation);
        };
    }, []);

    function handleLogout() {
        clearCredentials();
        setIsLoggedIn(false);
        window.location.hash = '#/';
        setPage('#/');
    }

    // Wenn niemand angemeldet ist, Login/Registrierung anzeigen
    if (!isLoggedIn) {
        return <AuthPage onLogin={() => setIsLoggedIn(true)} />;
    }

    return (
        <>
            <Header />

            <button onClick={handleLogout}>
                Abmelden
            </button>

            {page === '#/outfit-vorschlaege'
                ? <OutfitSuggestions />
                : page === '#/meine-kombinationen'
                    ? <SavedCombinations />
                    : page === '#/eigene-kombination'
                        ? <CreateCombination />
                        : page === '#/spiegel'
                            ? <Spiegel />
                            : page === '#/mein-kleiderschrank'
                                ? <MyItemsPage />
                                : <Home />
            }
        </>
    );
}

export default App;
