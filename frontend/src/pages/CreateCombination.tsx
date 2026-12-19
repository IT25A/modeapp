import { useState, useEffect } from "react";
import type { FormEvent } from "react";
import {getAuthHeaders} from "../api/auth.ts";

//aufbau Kleidungsstueck
interface Item {
    id: number;
    name: string;
    color: string | null;
    category: string;
    subCategory: string; // Unterkategorie des Kleidungsstücks
    borrowed: boolean;
}

//Unterseite zum manuellen Zusammenstellen eigener Outfits
export default function CreateCombination() {
    //const ownerId = 1; // vorläufig, bis die Anmeldung umgesetzt ist
    // Speichert die Filter für die Kleidungsarten
    const [categoryFilter, setCategoryFilter] = useState('');
    const [subCategoryFilter, setSubCategoryFilter] = useState('');

    const [items, setItems] = useState<Item[]>([]);
    const [error, setError] = useState('');
    //angabe eigene Kombi
    const[name, setName] = useState('');
    const[description, setDescription] = useState('');
    const [season, setSeason] = useState('');
    const [occasion, setOccasion] = useState('');

    // Speichert die IDs der ausgewählten Kleidungsstücke
    const [selectedItemIds, setSelectedItemIds] = useState<number[]>([]);

    // Lädt die verfügbaren Kleidungsstücke des Users
    async function loadItems() {
        try {
            const response = await fetch('/api/items/mine', {
                headers: getAuthHeaders()
            });
            if (!response.ok) {
                throw new Error('Laden fehlgeschlagen');
            }

            const data: Item[] = await response.json();

            // Ausgeliehene Kleidungsstücke ausschließen
            setItems(data.filter(item => !item.borrowed));

        } catch {
            setError('Kleidungsstücke konnten nicht geladen werden.');
        }
    }

    // Fügt ein Kleidungsstück zur Auswahl hinzu oder entfernt es
    function toggleItem(itemId: number) {

        if (selectedItemIds.includes(itemId)) {
            setSelectedItemIds(selectedItemIds.filter(id => id !== itemId));
        } else {
            setSelectedItemIds([...selectedItemIds, itemId]);
        }
    }
        /** Speichert die selbst erstellte Kombination im Backend. */
        async function saveCombination(event: FormEvent<HTMLFormElement>) {

            // Verhindert das Neuladen der Seite beim Absenden
            event.preventDefault();

            setError('');

            // Überprüft, ob mindestens ein Kleidungsstück ausgewählt wurde
            if (selectedItemIds.length === 0) {
                setError('Bitte mindestens ein Kleidungsstück auswählen.');
                return;
            }
            // Ermittelt die ausgewählten Kleidungsstücke
            const selectedItems = items.filter(item =>
                selectedItemIds.includes(item.id)
            );

            // Prüft, welche Kleidungskategorien vorhanden sind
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

            // Prüft, ob mehrere Ganzkörper-Kleidungsstücke ausgewählt wurden
            if (fullBodyCount > 1) {
                warnings.push('Du hast mehrere Kleider oder Jumpsuits ausgewählt.');
            }

            // Prüft, ob ein Kleid oder Jumpsuit mit einem Unterteil kombiniert wurde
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


            try {
                const response = await fetch('/api/combinations', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        ...getAuthHeaders()
                    },
                    body: JSON.stringify({
                        name: name.trim(),
                        description: description || null,
                        season: season || null,
                        occasion: occasion || null,
                        itemIds: selectedItemIds
                    })
                });
                // Prüft, ob die Kombination bereits vorhanden ist
                if (response.status === 409) {
                    window.alert('Dieses Outfit ist bereits gespeichert!');
                    return;
                }

                if (!response.ok) {
                    throw new Error('Speichern fehlgeschlagen');
                }

                alert('Kombination erfolgreich gespeichert!');

                // Eingabefelder und Auswahl nach dem Speichern zurücksetzen
                setName('');
                setDescription('');
                setSeason('');
                setOccasion('');
                setSelectedItemIds([]);

            } catch {
                setError('Die Kombination konnte nicht gespeichert werden.');
            }

    }

    // Lädt die Kleidungsstücke beim Öffnen der Unterseite
    useEffect(() => {
        loadItems();
    }, []);
    // Ermittelt die verfügbaren Unterkategorien der ausgewählten Hauptkategorie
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
        <main className="create-combination-page">

            <header className="page-header">
                <div>
                    <h1>Outfit zusammenstellen</h1>
                    <p>
                        Stelle dein eigenes Outfit aus deinem Kleiderschrank zusammen.
                    </p>
                </div>
            </header>

            <form onSubmit={saveCombination}>

                {/* Angaben zur Kombination */}
                <section className="combination-section">
                    <h2>Angaben zur Kombination</h2>

                    <div className="combination-details">

                        <label>
                            Name *
                            <input
                                type="text"
                                placeholder="z. B. Casual Uni Look"
                                value={name}
                                onChange={event => setName(event.target.value)}
                                required
                            />
                        </label>

                        <label>
                            Beschreibung
                            <textarea
                                placeholder="Beschreibe dein Outfit ..."
                                value={description}
                                onChange={event => setDescription(event.target.value)}
                                maxLength={1000}
                            />
                        </label>

                        <label>
                            Jahreszeit
                            <select
                                value={season}
                                onChange={event => setSeason(event.target.value)}
                            >
                                <option value="">Bitte auswählen</option>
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
                                value={occasion}
                                onChange={event => setOccasion(event.target.value)}
                            >
                                <option value="">Bitte auswählen</option>
                                <option value="UNI">Uni</option>
                                <option value="DATE">Date</option>
                                <option value="PARTY">Party</option>
                                <option value="WORK">Arbeit</option>
                                <option value="OUTDOOR">Outdoor</option>
                                <option value="SPORT">Sport</option>
                                <option value="FORMAL">Festlich</option>
                            </select>
                        </label>

                    </div>
                </section>

                {/* Kleiderschrank */}
                <section className="combination-section">
                    <div className="combination-section-header">
                        <div>
                            <h2>Mein Kleiderschrank</h2>
                            <p>Wähle die Kleidungsstücke für dein Outfit aus.</p>
                        </div>

                        <span className="selection-count">
                            {selectedItemIds.length} ausgewählt
                        </span>
                    </div>

                    {/* Filter */}
                    <div className="combination-filters">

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
                            className="filter-reset"
                            onClick={() => {
                                setCategoryFilter('');
                                setSubCategoryFilter('');
                            }}
                        >
                            Filter zurücksetzen
                        </button>

                    </div>

                    <p className="combination-results">
                        {filteredItems.length} Kleidungsstücke gefunden
                    </p>

                    {error && (
                        <p className="error-message" role="alert">
                            {error}
                        </p>
                    )}

                    {/* Kleidungsstücke */}
                    {filteredItems.length > 0 ? (

                        <div className="combination-item-grid">

                            {filteredItems.map(item => (
                                <label
                                    key={item.id}
                                    className={`combination-item ${
                                        selectedItemIds.includes(item.id)
                                            ? 'selected'
                                            : ''
                                    }`}
                                >
                                    <input
                                        type="checkbox"
                                        checked={selectedItemIds.includes(item.id)}
                                        onChange={() => toggleItem(item.id)}
                                    />

                                    <div className="combination-item-content">
                                        <h3>{item.name}</h3>
                                        <p>{item.subCategory}</p>
                                        <span>
                                            {item.color || 'Keine Farbe angegeben'}
                                        </span>
                                    </div>
                                </label>
                            ))}

                        </div>

                    ) : (
                        <div className="empty-state">
                            <h2>Keine Kleidungsstücke gefunden</h2>
                            <p>
                                Passe deine Filter an oder füge neue
                                Kleidungsstücke hinzu.
                            </p>
                        </div>
                    )}

                </section>

                {/* Ausgewählte Kleidungsstücke */}
                <section className="combination-section selected-section">

                    <div className="combination-section-header">
                        <div>
                            <h2>Meine Auswahl</h2>
                            <p>Diese Kleidungsstücke gehören zu deinem Outfit.</p>
                        </div>

                        <span className="selection-count">
                            {selectedItemIds.length}
                        </span>
                    </div>

                    {selectedItemIds.length > 0 ? (

                        <div className="selected-items">

                            {items
                                .filter(item => selectedItemIds.includes(item.id))
                                .map(item => (
                                    <div key={item.id} className="selected-item">
                                        <div>
                                            <strong>{item.name}</strong>
                                            <span>{item.color || 'Keine Farbe'}</span>
                                        </div>

                                        <button
                                            type="button"
                                            className="remove-item"
                                            aria-label={`${item.name} entfernen`}
                                            onClick={() => toggleItem(item.id)}
                                        >
                                            ×
                                        </button>
                                    </div>
                                ))}

                        </div>

                    ) : (
                        <p className="selection-empty">
                            Du hast noch keine Kleidungsstücke ausgewählt.
                        </p>
                    )}

                    <div className="combination-actions">
                        {!name.trim() && (
                            <p
                                className="selection-empty"
                                style={{ margin: '0 12px 0 0', alignSelf: 'center' }}
                            >
                                Bitte gib oben einen Namen für deine Kombination ein!⚠️
                            </p>
                        )}
                        <button
                            type="submit"
                            disabled={!name.trim() || selectedItemIds.length === 0}
                        >
                            Kombination speichern
                        </button>
                    </div>

                </section>

            </form>

        </main>
    );

}