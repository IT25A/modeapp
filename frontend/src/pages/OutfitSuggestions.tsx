
import {getAuthHeaders} from "../api/auth.ts";
import { useState, useRef } from 'react';

interface Item { //wie ein Item.Objekt aufgebaut ist
    id: number;
    name: string;
    color: string | null;
    category: string;
}

export default function OutfitSuggestions() {


    const [season, setSeason] = useState(''); //string
    const [occasion, setOccasion] = useState(''); //string

    const [items, setItems] = useState<Item[]>([]); //liste
    const [suggestions, setSuggestions] = useState<number[][]>([]);

    const [loading, setLoading] = useState(false);
    const [searched, setSearched] = useState(false);
    const [error, setError] = useState('');
    const [appliedFilters, setAppliedFilters] = useState({ season: '', occasion: '' }); //merkt sich die filter
    const savingRef = useRef(false);

    // Ruft Kleidungsstücke und passende Outfit-Vorschläge ab
    async function loadSuggestions() {
        if (savingRef.current) return;

        setLoading(true);
        setError('');
        setSearched(false); //bereits eine Suche erfolgreich durchgeführt wurde
        setSuggestions([]);

        try {
            const params = new URLSearchParams();

            if (season) {
                params.append('season', season);
            }

            if (occasion) {
                params.append('occasion', occasion);
            }

            // Kleidungsstücke aus dem Backend abrufen
            const itemsResponse = await fetch(
                `/api/items/mine`,
            {
                headers: getAuthHeaders()
            }
            );

            // Outfit-Vorschläge aus dem Backend abrufen
            const suggestionsResponse = await fetch(
                `/api/combinations/suggestions?${params}`,
                {
                    headers: getAuthHeaders()
                }
            );

            if (!itemsResponse.ok || !suggestionsResponse.ok) {
                throw new Error('API-Anfrage fehlgeschlagen');
            }

            const itemsData: Item[] = await itemsResponse.json();
            const suggestionsData: number[][] =
                await suggestionsResponse.json();

            setItems(itemsData);
            setSuggestions(suggestionsData);
            setAppliedFilters({ season, occasion });
            setSearched(true);

        } catch {
            setError('Die Outfit-Vorschläge konnten nicht geladen werden.');
        } finally {
            setLoading(false);
        }
    }

    /** Speichert einen ausgewählten Outfit-Vorschlag. */
    async function saveOutfit(outfit: number[]) {
        if (savingRef.current) return;

        const name = window.prompt('Wie soll dein Outfit heißen?');

        if (name === null || name.trim() === '') {
            return;
        }

        savingRef.current = true;

        try {


            const response = await fetch('/api/combinations', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    ...getAuthHeaders()
                },
                body: JSON.stringify({
                    name: name.trim(),
                    description: null,
                    season: appliedFilters.season || null,
                    occasion: appliedFilters.occasion || null,
                    itemIds: outfit
                })
            });


            if (response.status === 409) {
                window.alert('Dieses Outfit ist bereits gespeichert!');
                return;
            }

            if (!response.ok) {
                throw new Error('Speichern fehlgeschlagen');
            }

            window.alert('Outfit erfolgreich gespeichert!');

        } catch {
            window.alert('Das Outfit konnte nicht gespeichert werden.');
        } finally {
            savingRef.current = false;
        }
    }

    /*****************
     * HTML-SUGGESTION *
     ****************/
    return (
        <main className="outfit-suggestions-page">

            <header className="page-header">
                <h1>Outfit-Vorschläge</h1>
                <p>
                    Lass dich inspirieren und entdecke neue Kombinationen
                    aus deinem Kleiderschrank.
                </p>
            </header>
            <section className="suggestion-filter-panel">
                <div className="suggestion-section-header">
                    <div>
                        <h2>Finde dein Outfit</h2>
                        <p>
                            Wähle eine Jahreszeit und einen Anlass,
                            um passende Outfits zu entdecken.
                        </p>
                    </div>
                </div>

                <div className="suggestion-filters">
                    <label>
                        Jahreszeit
                        <select
                            value={season}
                            onChange={event => setSeason(event.target.value)}
                        >
                            <option value="">Alle Jahreszeiten</option>
                            <option value="SPRING">Frühling</option>
                            <option value="SUMMER">Sommer</option>
                            <option value="AUTUMN">Herbst</option>
                            <option value="WINTER">Winter</option>
                            <option value="MODERATE">Mild</option>
                        </select>
                    </label>

                    <label>
                        Anlass
                        <select
                            value={occasion}
                            onChange={event => setOccasion(event.target.value)}
                        >
                            <option value="">Alle Anlässe</option>
                            <option value="UNI">Uni</option>
                            <option value="DATE">Date</option>
                            <option value="PARTY">Party</option>
                            <option value="WORK">Arbeit</option>
                            <option value="OUTDOOR">Outdoor</option>
                            <option value="SPORT">Sport</option>
                            <option value="FORMAL">Formell</option>
                        </select>
                    </label>

                    <button
                        type="button"
                        onClick={loadSuggestions}
                        disabled={loading}
                    >
                        {loading ? 'Outfits werden erstellt...' : 'Outfits generieren'}
                    </button>
                </div>
            </section>

            {error && (
                <p className="error-message" role="alert">
                    {error}
                </p>
            )}

            {loading && (
                <div className="suggestion-empty-state">
                    <p>Deine Outfits werden zusammengestellt ...</p>
                </div>
            )}

            {searched && !loading && suggestions.length === 0 && (
                <div className="suggestion-empty-state">
                    <h2>Keine passenden Outfits gefunden</h2>
                    <p>
                        Versuche es mit einer anderen Jahreszeit
                        oder einem anderen Anlass.
                    </p>
                </div>
            )}

            {!searched && !loading && (
                <div className="suggestion-empty-state suggestion-welcome">
                    <h2>Dein Kleiderschrank, neue Möglichkeiten.</h2>
                    <p>
                        Lass dir inspirierende Kombinationen aus deinen
                        Kleidungsstücken zusammenstellen.
                    </p>
                </div>
            )}

            {suggestions.length > 0 && (
                <section className="suggestion-results">

                    <div className="suggestion-results-header">
                        <div>
                            <h2>Deine Outfit-Vorschläge</h2>
                            <p>
                                Wir haben {suggestions.length} Kombinationen
                                für dich gefunden.
                            </p>
                        </div>
                        <span className="suggestion-count">
                            {suggestions.length} Outfits
                        </span>
                    </div>

                    <div className="suggestion-grid">
                        {suggestions.map((outfit, index) => (
                            <article
                                className="suggestion-card"
                                key={outfit.join('-')}
                            >
                                <div className="suggestion-card-heading">
                                    <span className="suggestion-number">
                                        {String(index + 1).padStart(2, '0')}
                                    </span>
                                    <h3>Outfit {index + 1}</h3>
                                </div>

                                <div className="suggestion-items">
                                    {outfit.map(itemId => {
                                        const item = items.find(
                                            item => item.id === itemId
                                        );

                                        return (
                                            <div
                                                className="suggestion-item"
                                                key={itemId}
                                            >
                                                <div>
                                                    <span className="suggestion-item-name">
                                                        {item?.name ?? `Item ${itemId}`}
                                                    </span>
                                                    <span className="suggestion-item-color">
                                                        {item
                                                            ? item.color ?? 'Keine Farbe angegeben'
                                                            : ' '}
                                                    </span>
                                                </div>
                                                <span className="suggestion-item-category">
                                                    {item?.category ?? ''}
                                                </span>
                                            </div>
                                        );
                                    })}
                                </div>

                                <div className="suggestion-card-footer">
                                    <button
                                        type="button"
                                        onClick={() => saveOutfit(outfit)}
                                    >
                                        Outfit speichern
                                    </button>
                                </div>
                            </article>
                        ))}
                    </div>
                </section>
            )}

        </main>
    );
}
