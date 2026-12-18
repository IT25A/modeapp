/**
 *
 * Combination[]    Array mit gespeicherten Outfits
 * setCombinations()    Speichert die erhaltenen Outfits im State
 * useEffect()  Führt beim Öffnen der Unterseite den Datenabruf aus
 * map()    Erstellt für jedes gespeicherte Outfit eine Karte
 * find()   Findet das Kleidungsstück anhand seiner ID
 *
 */
import OutfitCheck from '../components/OutfitCheck';
import { useEffect, useState } from 'react';
import {getAuthHeaders} from "../api/auth.ts";

interface Combination {
    id: number;
    name: string;
    itemIds: number[];
    description: string | null;
    season: string | null;
    occasion: string | null;
}

// Aufbau der paginierten Antwort vom Backend
interface PaginatedResponse {
    content: Combination[];
    page: {
        size: number;
        number: number;
        totalElements: number;
        totalPages: number;
    };
}

interface Item {
    id: number;
    name: string;
    color: string | null;
    category: string;
    borrowed: boolean;
    subCategory: string;
}

export default function SavedCombinations() {

    //const ownerId = 1;

    const [combinations, setCombinations] = useState<Combination[]>([]);
    const [items, setItems] = useState<Item[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [deleting, setDeleting] = useState(false);
    const [editing, setEditing] = useState(false);

    // Speichert die Kombination, die aktuell bearbeitet wird
    const [editingCombination, setEditingCombination] =
        useState<Combination | null>(null);

    // Speichert die aktuelle Seite und die Gesamtanzahl der Seiten
    const [page, setPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [reloadVersion, setReloadVersion] = useState(0);
    // Speichert die ausgewählten Filter für gespeicherte Kombinationen
    const [nameFilter, setNameFilter] = useState('');
    const [seasonFilter, setSeasonFilter] = useState('');
    const [occasionFilter, setOccasionFilter] = useState('');
    // Filter für Kleidungsstücke im Bearbeitungsbereich
    const [categoryFilter, setCategoryFilter] = useState('');
    const [subCategoryFilter, setSubCategoryFilter] = useState('');

    const size = 2; // Anzahl der Kombinationen pro Seite


    /** Lädt gespeicherte Kombinationen und Kleidungsstücke. */
    useEffect(() => {

        async function loadCombinations() {

            // Zeigt den Ladezustand auch beim Seitenwechsel an
            setLoading(true);
            setError('');

            try {
                // Erstellt die Parameter für Pagination und Filterung
                const params = new URLSearchParams({
                    page: String(page),
                    size: String(size),
                    name: nameFilter
                });

                // Fügt die optionalen Filter hinzu
                if (seasonFilter) {
                    params.set('season', seasonFilter);
                }

                if (occasionFilter) {
                    params.set('occasion', occasionFilter);
                }

                // Ruft die gefilterten Kombinationen seitenweise ab
                const response = await fetch(
                    `/api/combinations/mine?${params.toString()}`,
                {
                    headers: getAuthHeaders()
                }
                );
                // Lädt die eigenen Kleidungsstücke
                const itemsResponse = await fetch(
                    `/api/items/mine`,
                {        headers: getAuthHeaders()
                }
                );

                if (!response.ok || !itemsResponse.ok) {
                    throw new Error('API-Anfrage fehlgeschlagen');
                }

                // Liest die Kombinationen und Seiteninformationen aus der Antwort
                const data: PaginatedResponse = await response.json();

                setCombinations(data.content);
                setTotalPages(data.page.totalPages);

                // Verhindert eine ungültige Seite nach dem Löschen
                if (page > 0 && page >= data.page.totalPages) {
                    setPage(Math.max(0, data.page.totalPages - 1));
                }

                setItems(await itemsResponse.json());

            } catch {
                setError('Kombinationen konnten nicht geladen werden.');
            } finally {
                setLoading(false);
            }
        }

        loadCombinations();

    }, [page, reloadVersion, nameFilter, seasonFilter, occasionFilter]);


    /** Löscht eine gespeicherte Kombination. */
    async function deleteCombination(id: number) {

        if (!window.confirm('Möchtest du dieses Outfit wirklich löschen?')) {
            return;
        }

        setDeleting(true);

        try {
            const response = await fetch(
                `/api/combinations/mine/${id}`,
                {
                    method: 'DELETE',
                    headers: getAuthHeaders()

                }
            );

            if (!response.ok) {
                throw new Error('Löschen fehlgeschlagen');
            }

            setCombinations(previous =>
                previous.filter(combination => combination.id !== id)
            );

            // Lädt die aktuelle Seite nach dem Löschen erneut
            setReloadVersion(previous => previous + 1);

        } catch {
            window.alert('Das Outfit konnte nicht gelöscht werden.');
        } finally {
            setDeleting(false);
        }
    }


    /** Lädt eine gespeicherte Kombination zur Bearbeitung. */
    async function editCombination(id: number) {

        setEditing(true);

        try {
            const response = await fetch(`/api/combinations/${id}`,
                {
                    headers: getAuthHeaders()
                }
            );

            if (!response.ok) {
                throw new Error('Laden fehlgeschlagen');
            }

            const combination: Combination = await response.json();

            // Speichert die bisherige Kombination zur Bearbeitung
            setEditingCombination(combination);

        } catch {
            window.alert('Das Outfit konnte nicht geladen werden.');
        } finally {
            setEditing(false);
        }
    }


    /** Speichert die Änderungen einer bestehenden Kombination. */
    async function updateCombination() {

        if (!editingCombination) {
            return;
        }

        // Prüft, ob ein Name eingegeben wurde
        if (!editingCombination.name.trim()) {
            window.alert('Bitte einen Namen eingeben.');
            return;
        }

        // Prüft, ob mindestens ein Kleidungsstück ausgewählt wurde
        if (editingCombination.itemIds.length === 0) {
            window.alert('Bitte mindestens ein Kleidungsstück auswählen.');
            return;
        }

        // Ermittelt die ausgewählten Kleidungsstücke
        const selectedItems = items.filter(item =>
            editingCombination.itemIds.includes(item.id)
        );

        // Prüft die vorhandenen Kleidungskategorien
        // Zählt die ausgewählten Kleidungsstücke nach Kategorien
        const topCount = selectedItems.filter(item => item.category === 'TOP').length;
        const bottomCount = selectedItems.filter(item => item.category === 'BOTTOM').length;
        const fullBodyCount = selectedItems.filter(item => item.category === 'FULL_BODY').length;
        const shoesCount = selectedItems.filter(item => item.category === 'SHOES').length;

        // Sammelt Hinweise zu ungewöhnlichen oder unvollständigen Outfits
        const warnings: string[] = [];

        // Prüft, ob das Outfit vollständig ist
        const isComplete =
            (fullBodyCount > 0 || (topCount > 0 && bottomCount > 0))
            && shoesCount > 0;

        if (!isComplete) {
            warnings.push('Dein Outfit ist möglicherweise unvollständig.');
        }

        // Prüft, ob mehrere Unterteile ausgewählt wurden
        if (bottomCount > 1) {
            warnings.push('Du hast mehrere Hosen oder Röcke ausgewählt.');
        }

        // Prüft, ob mehrere Paar Schuhe ausgewählt wurden
        if (shoesCount > 1) {
            warnings.push('Du hast mehrere Paar Schuhe ausgewählt.');
        }

        // Prüft, ob mehrere Kleider oder Jumpsuits ausgewählt wurden
        if (fullBodyCount > 1) {
            warnings.push('Du hast mehrere Kleider oder Jumpsuits ausgewählt.');
        }

        // Prüft die Kombination von Kleidern und Unterteilen
        if (fullBodyCount > 0 && bottomCount > 0) {
            warnings.push('Du hast ein Kleid oder einen Jumpsuit mit einem Unterteil kombiniert.');
        }

        // Zeigt alle Hinweise gemeinsam an, ohne das Speichern zu verbieten
        if (warnings.length > 0) {
            const confirmed = window.confirm(
                warnings.join('\n\n') +
                '\n\nMöchtest du das Outfit trotzdem speichern?'
            );

            if (!confirmed) {
                return;
            }
        }


        setEditing(true);

        try {
            const response = await fetch(
                `/api/combinations/${editingCombination.id}`,
                {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json',
                        ...getAuthHeaders()

                    },
                    body: JSON.stringify({
                        name: editingCombination.name.trim(),
                        description: editingCombination.description,
                        season: editingCombination.season,
                        occasion: editingCombination.occasion,
                        itemIds: editingCombination.itemIds
                    })
                }
            );

            if (!response.ok) {
                throw new Error('Bearbeiten fehlgeschlagen');
            }

            const updated: Combination = await response.json();

            // Aktualisiert die bearbeitete Kombination in der Anzeige
            setCombinations(previous =>
                previous.map(combination =>
                    combination.id === updated.id ? updated : combination
                )
            );

            // Lädt die aktuelle Seite nach dem Bearbeiten erneut
            setReloadVersion(previous => previous + 1);

            // Schließt den Bearbeitungsbereich
            setEditingCombination(null);

            window.alert('Kombination erfolgreich bearbeitet.');

        } catch {
            window.alert('Die Kombination konnte nicht gespeichert werden.');
        } finally {
            setEditing(false);
        }
    }
    // Ermittelt die verfügbaren Unterkategorien
    const availableSubCategories = [...new Set(
        items
            .filter(item => !categoryFilter || item.category === categoryFilter)
            .map(item => item.subCategory)
    )];

    // Filtert die angezeigten Kleidungsstücke
    const filteredItems = items.filter(item =>
        (!categoryFilter || item.category === categoryFilter) &&
        (!subCategoryFilter || item.subCategory === subCategoryFilter)
    );

    return (
        <main style={{ padding: '32px' }}>

            <h1>Meine Kombinationen</h1>
            {/* Filter für gespeicherte Kombinationen */}
            <section>
                <h2>Kombinationen filtern</h2>

                <label>
                    Name:
                    <input
                        type="text"
                        value={nameFilter}
                        placeholder="Outfit suchen..."
                        onChange={event => {
                            setNameFilter(event.target.value);
                            setPage(0);
                        }}
                    />
                </label>

                <label>
                    Jahreszeit:
                    <select
                        value={seasonFilter}
                        onChange={event => {
                            setSeasonFilter(event.target.value);
                            setPage(0);
                        }}
                    >
                        <option value="">Alle Jahreszeiten</option>
                        <option value="SPRING">Frühling</option>
                        <option value="SUMMER">Sommer</option>
                        <option value="AUTUMN">Herbst</option>
                        <option value="WINTER">Winter</option>
                        <option value="MODERATE">Mild</option>
                        <option value="ALL_SEASONS">Ganzjährig</option>
                    </select>
                </label>

                <label>
                    Anlass:
                    <select
                        value={occasionFilter}
                        onChange={event => {
                            setOccasionFilter(event.target.value);
                            setPage(0);
                        }}
                    >
                        <option value="">Alle Anlässe</option>
                        <option value="UNI">Uni</option>
                        <option value="DATE">Date</option>
                        <option value="PARTY">Party</option>
                        <option value="WORK">Arbeit</option>
                        <option value="OUTDOOR">Outdoor</option>
                        <option value="SPORT">Sport</option>
                        <option value="FORMAL">Festlich</option>
                    </select>
                </label>

                {/* Setzt sämtliche Filter zurück */}
                <button onClick={() => {
                    setNameFilter('');
                    setSeasonFilter('');
                    setOccasionFilter('');
                    setPage(0);
                }}>
                    Filter zurücksetzen
                </button>
            </section>

            {/* Bearbeitungsbereich für die ausgewählte Kombination */}
            {editingCombination && (
                <section>
                    <h2>Kombination bearbeiten</h2>

                    <label>
                        Name:
                        <input
                            type="text"
                            value={editingCombination.name}
                            onChange={event => setEditingCombination({
                                ...editingCombination,
                                name: event.target.value
                            })}
                        />
                    </label>

                    <h3>Kleidungsstücke auswählen</h3>
                    {/* Filter nach Hauptkategorie */}
                    <label>
                        Kategorie:
                        <select
                            value={categoryFilter}
                            onChange={event => {
                                setCategoryFilter(event.target.value);
                                setSubCategoryFilter('');
                            }}
                        >
                            <option value="">Alle Kategorien</option>
                            <option value="TOP">Oberteile</option>
                            <option value="BOTTOM">Unterteile</option>
                            <option value="FULL_BODY">Kleider und Jumpsuits</option>
                            <option value="SHOES">Schuhe</option>
                            <option value="JEWELRY">Schmuck</option>
                            <option value="ACCESSORIES">Accessoires</option>
                        </select>
                    </label>

                    {/* Filter nach Unterkategorie */}
                    <label>
                        Kleidungsart:
                        <select
                            value={subCategoryFilter}
                            onChange={event => setSubCategoryFilter(event.target.value)}
                        >
                            <option value="">Alle Kleidungsarten</option>

                            {availableSubCategories.map(subCategory => (
                                <option key={subCategory} value={subCategory}>
                                    {subCategory}
                                </option>
                            ))}
                        </select>
                    </label>

                    {/* Setzt beide Kleidungsfilter zurück */}
                    <button
                        type="button"
                        onClick={() => {
                            setCategoryFilter('');
                            setSubCategoryFilter('');
                        }}
                    >
                        Kleidungsfilter zurücksetzen
                    </button>

                    {filteredItems
                        .filter(item => !item.borrowed ||
                            editingCombination.itemIds.includes(item.id))
                        .map(item => (
                            <div key={item.id}>
                                <label>
                                    <input
                                        type="checkbox"
                                        checked={editingCombination.itemIds.includes(item.id)}
                                        onChange={() => {
                                            const selectedIds = editingCombination.itemIds;

                                            setEditingCombination({
                                                ...editingCombination,
                                                itemIds: selectedIds.includes(item.id)
                                                    ? selectedIds.filter(id => id !== item.id)
                                                    : [...selectedIds, item.id]
                                            });
                                        }}
                                    />
                                    {item.name} – {item.color}
                                </label>
                            </div>
                        ))}

                    <button
                        onClick={updateCombination}
                        disabled={editing}
                    >
                        Änderungen speichern
                    </button>

                    <button onClick={() => setEditingCombination(null)}>
                        Abbrechen
                    </button>
                </section>
            )}

            {loading && <p>Wird geladen...</p>}

            {error && <p>{error}</p>}

            {!loading && !error && combinations.length === 0 && (
                <p>Keine passenden Kombinationen gefunden.</p>
            )}

            <div style={{
                display: 'flex',
                flexWrap: 'wrap',
                gap: '20px'
            }}>

                {combinations.map(combination => (

                    <article
                        key={combination.id}
                        style={{
                            border: '1px solid #ccc',
                            borderRadius: '12px',
                            padding: '24px'
                        }}
                    >
                        <h2>{combination.name}</h2>

                        {combination.itemIds.map(itemId => {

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
                        <OutfitCheck
                            items={items}
                            itemIds={combination.itemIds}
                        />

                        <button
                            onClick={() => deleteCombination(combination.id)}
                            disabled={deleting}
                        >
                            Löschen
                        </button>

                        <button
                            onClick={() => editCombination(combination.id)}
                            disabled={editing || deleting}
                        >
                            Bearbeiten
                        </button>

                    </article>
                ))}

            </div>

            {/* Navigation zwischen den Seiten */}
            <div>
                <button
                    disabled={page === 0 || loading || editing || deleting}
                    onClick={() => setPage(previous => previous - 1)}
                >
                    Zurück
                </button>

                <span>
                    Seite {totalPages === 0 ? 0 : page + 1} von {totalPages}
                </span>

                <button
                    disabled={page + 1 >= totalPages || loading || editing || deleting}
                    onClick={() => setPage(previous => previous + 1)}
                >
                    Weiter
                </button>
            </div>

        </main>
    );
}