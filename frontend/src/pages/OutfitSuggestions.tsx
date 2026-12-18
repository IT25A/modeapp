import { useState } from 'react';
import {getAuthHeaders} from "../api/auth.ts";

interface Item { //wie ein Item.Objekt aufgebaut ist
    id: number;
    name: string;
    color: string | null;
    category: string;
}

export default function OutfitSuggestions() {

    //const ownerId = 1; //vorläufig

    const [season, setSeason] = useState(''); //string
    const [occasion, setOccasion] = useState(''); //string

    const [items, setItems] = useState<Item[]>([]); //liste
    const [suggestions, setSuggestions] = useState<number[][]>([]);

    const [loading, setLoading] = useState(false);
    const [searched, setSearched] = useState(false);
    const [error, setError] = useState('');
    const [appliedFilters, setAppliedFilters] = useState({ season: '', occasion: '' }); //merkt sich die filter
    const [saving, setSaving] = useState(false);//

    // Ruft Kleidungsstücke und passende Outfit-Vorschläge ab
    async function loadSuggestions() {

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

        const name = window.prompt('Wie soll dein Outfit heißen?');

        if (name === null || name.trim() === '') {
            return;
        }

        setSaving(true);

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

            if (!response.ok) {
                throw new Error('Speichern fehlgeschlagen');
            }

            window.alert('Outfit erfolgreich gespeichert!');

        } catch {
            window.alert('Das Outfit konnte nicht gespeichert werden.');
        } finally {
            setSaving(false);
        }
    }

    /*****************
     * HTML-SUGGESTION *
     ****************/
    return (
        <main style={{ padding: '32px' }}>

            <h1>Outfit-Vorschläge</h1>

            <p>
                Entdecke passende Kombinationen aus deinem Kleiderschrank.
            </p>

            <div style={{ margin: '24px 0' }}>

                <label>
                    Jahreszeit: {' '}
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

                {' '}

                <label>
                    Anlass: {' '}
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

                {' '}

                <button
                    onClick={loadSuggestions}
                    disabled={loading || saving}
                >
                    {loading ? 'Wird geladen...' : 'Outfits generieren'}
                </button>

            </div>

            {error && <p role="alert">{error}</p>}

            {searched && suggestions.length === 0 && (
                <p>Keine passenden Outfits gefunden.</p>
            )}

            <div style={{
                display: 'flex',
                flexWrap: 'wrap',
                gap: '20px'
            }}>

                {suggestions.map((outfit, index) => (

                    <article
                        key={outfit.join('-')}
                        style={{
                            border: '1px solid #ccc',
                            borderRadius: '12px',
                            padding: '24px',
                            minWidth: '200px'
                        }}
                    >

                        <h2>Outfit {index + 1}</h2>

                        {outfit.map(itemId => {

                            const item = items.find(
                                item => item.id === itemId
                            );

                            return (
                                <p key={itemId}>
                                    {item
                                        ? `${item.name} – ${item.color ?? 'Keine Farbe'}`
                                        : `Item ${itemId}`}
                                </p>
                            );
                        })}
                        <button
                            onClick={() => saveOutfit(outfit)}
                            disabled={saving}
                        >
                            {saving ? 'Wird gespeichert...' : 'Outfit speichern'}
                        </button>
                    </article>
                ))}

            </div>

        </main>
    );
}
/**
 * Nutzer wählt Sommer
 *         ↓
 * React merkt sich die Auswahl (State)
 *         ↓
 * Nutzer klickt auf den Button
 *         ↓
 * fetch() sendet eine GET-Anfrage
 *         ↓
 * Spring Boot berechnet die Outfits
 *         ↓
 * React erhält die Antwort
 *         ↓
 * setSuggestions() aktualisiert den State
 *         ↓
 * Die Outfits erscheinen auf der Webseite
 */