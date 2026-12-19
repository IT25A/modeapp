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
import { useEffect, useState, useRef } from 'react';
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
    const editPanelRef = useRef<HTMLElement>(null);

    const editingId = editingCombination?.id;

// Scrollt beim Öffnen zum Bearbeitungsbereich
    useEffect(() => {
        if (editingId !== undefined) {
            editPanelRef.current?.scrollIntoView({
                behavior: 'smooth',
                block: 'start'
            });
        }
    }, [editingId]);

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

    const size = 4; // Anzahl der Kombinationen pro Seite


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
                `/api/combinations/${id}`,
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

            if (response.status === 409) {
                window.alert('Dieses Outfit ist bereits gespeichert!');
                return;
            }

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
        <main className="saved-combinations-page">

            <header className="page-header">
                <h1>Meine Kombinationen</h1>
                <p>
                    Deine liebsten Outfits auf einen Blick.
                    Verwalte, bearbeite und entdecke deine gespeicherten Looks.
                </p>
            </header>

            {/* Filterbereich */}
            <section className="saved-filter-panel">
                <div className="saved-section-heading">
                    <div>
                        <h2>Mein Outfit-Archiv</h2>
                        <p>Finde eine Kombination aus deinen gespeicherten Looks.</p>
                    </div>
                </div>

                <div className="saved-filters">
                    <label>
                        Outfit suchen
                        <input
                            type="text"
                            value={nameFilter}
                            placeholder="Name eingeben..."
                            onChange={event => {
                                setNameFilter(event.target.value);
                                setPage(0);
                            }}
                        />
                    </label>

                    <label>
                        Jahreszeit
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
                        Anlass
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

                    <button
                        type="button"
                        className="saved-reset-button"
                        onClick={() => {
                            setNameFilter('');
                            setSeasonFilter('');
                            setOccasionFilter('');
                            setPage(0);
                        }}
                    >
                        Filter zurücksetzen
                    </button>
                </div>
            </section>

            {/* Bearbeitungsbereich */}
            {editingCombination && (
                <section
                    className="saved-edit-panel"
                    ref={editPanelRef}
                    style={{ scrollMarginTop: '100px' }}
                >
                    <div className="saved-section-heading">
                        <div>
                            <h2>Outfit bearbeiten</h2>
                            <p>
                                Passe den Namen an und stelle deine Kombination
                                neu zusammen.
                            </p>
                        </div>
                        <button
                            type="button"
                            className="saved-close-button"
                            onClick={() => setEditingCombination(null)}
                        >
                            Abbrechen
                        </button>
                    </div>

                    <div className="saved-filters"> {/* NEU */}
                    <label className="saved-name-field">
                        Name deiner Kombination
                        <input
                            type="text"
                            value={editingCombination.name}
                            onChange={event => setEditingCombination({
                                ...editingCombination,
                                name: event.target.value
                            })}
                        />
                    </label>
                    </div> {/* NEU */}

                    <div className="saved-edit-divider" />

                    <div className="saved-section-heading">
                        <div>
                            <h3>Kleidungsstücke</h3>
                            <p>
                                {editingCombination.itemIds.length} Kleidungsstücke
                                ausgewählt
                            </p>
                        </div>
                    </div>

                    <div className="saved-edit-filters">
                        <label>
                            Kategorie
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

                        <label>
                            Kleidungsart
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

                        <button
                            type="button"
                            className="saved-reset-button"
                            onClick={() => {
                                setCategoryFilter('');
                                setSubCategoryFilter('');
                            }}
                        >
                            Filter zurücksetzen
                        </button>
                    </div>

                    <div className="saved-edit-items">
                        {filteredItems
                            .filter(item =>
                                !item.borrowed ||
                                editingCombination.itemIds.includes(item.id)
                            )
                            .map(item => {
                                const selected =
                                    editingCombination.itemIds.includes(item.id);

                                return (
                                    <label
                                        key={item.id}
                                        className={`saved-edit-item ${selected ? 'selected' : ''}`}
                                    >
                                        <input
                                            type="checkbox"
                                            checked={selected}
                                            onChange={() => {
                                                const selectedIds =
                                                    editingCombination.itemIds;

                                                setEditingCombination({
                                                    ...editingCombination,
                                                    itemIds: selected
                                                        ? selectedIds.filter(id => id !== item.id)
                                                        : [...selectedIds, item.id]
                                                });
                                            }}
                                        />

                                        <span className="saved-edit-item-info">
                                            <span className="saved-edit-item-name">
                                                {item.name}
                                            </span>
                                            <span className="saved-edit-item-details">
                                                {item.color ?? 'Keine Farbe'} · {item.subCategory}
                                            </span>
                                        </span>
                                    </label>
                                );
                            })}
                    </div>

                    <div className="saved-edit-actions">
                        <button
                            type="button"
                            onClick={updateCombination}
                            disabled={editing}
                        >
                            {editing ? 'Wird gespeichert...' : 'Änderungen speichern'}
                        </button>

                        <button
                            type="button"
                            className="saved-cancel-button"
                            onClick={() => setEditingCombination(null)}
                        >
                            Abbrechen
                        </button>
                    </div>
                </section>
            )}

            {/* Ladezustand und Fehlermeldung */}
            {loading && (
                <div className="saved-empty-state">
                    <p>Deine Kombinationen werden geladen ...</p>
                </div>
            )}

            {error && (
                <p className="error-message" role="alert">
                    {error}
                </p>
            )}

            {!loading && !error && combinations.length === 0 && (
                <div className="saved-empty-state">
                    <h2>Noch keine Kombinationen gefunden</h2>
                    <p>
                        Sobald du Outfits speicherst, findest du sie hier
                        in deinem persönlichen Archiv.
                    </p>
                </div>
            )}

            {/* Gespeicherte Kombinationen */}
            {!loading && !error && combinations.length > 0 && (
                <section className="saved-results">

                    <div className="saved-results-heading">
                        <div>
                            <h2>Deine gespeicherten Outfits</h2>
                            <p>
                                Seite {page + 1} von {totalPages}
                            </p>
                        </div>
                    </div>

                    <div className="saved-combination-grid">
                        {combinations.map(combination => (
                            <article
                                className="saved-combination-card"
                                key={combination.id}
                            >
                                <div className="saved-card-heading">
                                    <div>
                                        <span className="saved-card-eyebrow">
                                            DEIN OUTFIT
                                        </span>
                                        <h3>{combination.name}</h3>
                                    </div>
                                    <span className="saved-card-icon">✦</span>
                                </div>

                                {combination.description && (
                                    <p className="saved-description">
                                        {combination.description}
                                    </p>
                                )}

                                <div className="saved-tags">
                                    {combination.season && (
                                        <span>{combination.season}</span>
                                    )}
                                    {combination.occasion && (
                                        <span>{combination.occasion}</span>
                                    )}
                                </div>

                                <div className="saved-card-divider" />

                                <div className="saved-card-items">
                                    <h4>Enthaltene Kleidungsstücke</h4>

                                    {combination.itemIds.map(itemId => {
                                        const item = items.find(
                                            item => item.id === itemId
                                        );

                                        return (
                                            <div
                                                className="saved-card-item"
                                                key={itemId}
                                            >
                                                <span className="saved-card-item-name">
                                                    {item?.name ?? `Item ${itemId}`}
                                                </span>
                                                <span className="saved-card-item-color">
                                                    {item
                                                        ? item.color ?? 'Keine Farbe'
                                                        : ''}
                                                </span>
                                            </div>
                                        );
                                    })}
                                </div>

                                <div className="saved-outfit-check">
                                    <OutfitCheck
                                        items={items}
                                        itemIds={combination.itemIds}
                                    />
                                </div>

                                <div className="saved-card-actions">
                                    <button
                                        type="button"
                                        onClick={() => editCombination(combination.id)}
                                        disabled={editing || deleting}
                                    >
                                        Bearbeiten
                                    </button>

                                    <button
                                        type="button"
                                        className="saved-delete-button"
                                        onClick={() => deleteCombination(combination.id)}
                                        disabled={deleting || editing}
                                    >
                                        {deleting ? 'Wird gelöscht...' : 'Löschen'}
                                    </button>
                                </div>
                            </article>
                        ))}
                    </div>

                    {/* Seitennavigation */}
                    <div className="item-pagination">
                        <button
                            type="button"
                            disabled={page === 0 || loading || editing || deleting}
                            onClick={() => setPage(previous => previous - 1)}
                        >
                            ← Zurück
                        </button>

                        <span>
                            Seite <strong>{page + 1}</strong> von {totalPages}
                        </span>

                        <button
                            type="button"
                            disabled={
                                page + 1 >= totalPages ||
                                loading ||
                                editing ||
                                deleting
                            }
                            onClick={() => setPage(previous => previous + 1)}
                        >
                            Weiter →
                        </button>
                    </div>
                </section>
            )}

        </main>
    );

}