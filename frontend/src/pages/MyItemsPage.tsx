import { useEffect, useState, useRef, useCallback } from "react";
import type { Item } from "../types/Item";
import type { ItemInput } from "../api/items";
import {
    getMyItems,
    createItem,
    updateItem,
    deleteItem
} from "../api/items";
import ItemCard from "../components/ItemCard";
import ItemForm from "../components/ItemForm";
import type {
    SortCriterion,
    SortDirection,
    ItemFilters
} from "../types/SortAndFilter";
import ItemSort from "../components/ItemSort";
import ItemFilter from "../components/ItemFilter";

/** Verwaltet den eigenen Kleiderschrank mit Funktionen zum Erstellen, Bearbeiten, Löschen, Filtern und Sortieren. */
function MyItemsPage() {
    const [items, setItems] = useState<Item[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const formRef = useRef<HTMLDivElement>(null);

    const [showForm, setShowForm] = useState(false);
    const [editingItem, setEditingItem] = useState<Item | null>(null);
    const [sortCriterion, setSortCriterion] =
        useState<SortCriterion | "">("");
    const [sortDirection, setSortDirection] =
        useState<SortDirection>("asc");

    const [filters, setFilters] = useState<ItemFilters>({
        category: "all",
        color: "all",
        season: "all",
        occasion: "all",
        borrowed: "all"
    });
    const [showFilters, setShowFilters] = useState<boolean>(false);

    const [page, setPage] = useState(0);
    const pageSize = 9; // Anzahl der Items pro Seite

    const totalPages = Math.ceil(items.length / pageSize);

    const currentPage = Math.min(
        page,
        Math.max(totalPages - 1, 0)
    );

    const paginatedItems = items.slice(
        currentPage * pageSize,
        (currentPage + 1) * pageSize
    );

    /** Setzt Sortierung und Filter auf ihre Standardwerte zurück. */
    function handleReset() {
        setPage(0);
        setSortCriterion("");
        setSortDirection("asc");
        setFilters({
            category: "all",
            color: "all",
            season: "all",
            occasion: "all",
            borrowed: "all"
        });
    }

    /** Lädt die Kleidungsstücke anhand der aktuellen Filter- und Sortiereinstellungen. */
    const loadItems = useCallback(async () => {
        try {
            setError(null);

            const data = await getMyItems(
                filters,
                sortCriterion,
                sortDirection
            );

            setItems(data);
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Items konnten nicht geladen werden."
            );
        } finally {
            setLoading(false);
        }
    }, [filters, sortCriterion, sortDirection]);

    // Kleidungsstücke bei Änderungen der Filter oder Sortierung neu laden
    // Kleidungsstücke bei Änderungen der Filter oder Sortierung neu laden
    useEffect(() => {
        const timeoutId = window.setTimeout(() => {
            void loadItems();
        }, 0);

        return () => {
            window.clearTimeout(timeoutId);
        };
    }, [loadItems]);

    
    /** Erstellt ein neues Kleidungsstück oder speichert Änderungen an einem bestehenden. */
    async function handleSave(data: ItemInput) {
        try {
            setError(null);

            if (editingItem) {
                await updateItem(editingItem.id, data);
            } else {
                await createItem(data);
            }

            // Daten einschließlich Bildstatus neu laden
            await loadItems();

            setShowForm(false);
            setEditingItem(null);
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Item konnte nicht gespeichert werden."
            );

            throw err;
        }
    }

    /** Öffnet das Bearbeitungsformular und scrollt zu diesem. */
    function handleEdit(item: Item) {
        setEditingItem(item);
        setShowForm(true);

        setTimeout(() => {
            formRef.current?.scrollIntoView({
                behavior: "smooth",
                block: "start"
            });
        }, 100);
    }

    /** Löscht ein Kleidungsstück nach Bestätigung durch den Benutzer. */
    async function handleDelete(id: number) {
        const confirmed = window.confirm(
            "Möchtest du dieses Item wirklich löschen?"
        );

        if (!confirmed) return;

        try {
            await deleteItem(id);

            setItems(current =>
                current.filter(item => item.id !== id)
            );
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Item konnte nicht gelöscht werden."
            );
        }
    }

    /** Schließt das Formular und beendet den aktuellen Bearbeitungsmodus. */
    function handleCancel() {
        setShowForm(false);
        setEditingItem(null);
    }

    if (loading) {
        return <p>Dein Kleiderschrank wird geladen ...</p>;
    }

    return (
        <main className="my-items-page">
            <header className="page-header">
                <div>
                    <h1>Mein Kleiderschrank</h1>
                    <p>Alle deine Kleidungsstücke auf einen Blick.</p>
                </div>

                <section className="organize-section">
                    <div className="organize-header">
                        <div>
                            <h2>Kleidungsstücke organisieren</h2>
                            <p>Finde genau das, was du suchst.</p>
                        </div>

                        <button type="button" onClick={handleReset}>
                            ↺ Zurücksetzen
                        </button>
                    </div>

                    <ItemSort
                        sortCriterion={sortCriterion}
                        sortDirection={sortDirection}
                        onCriterionChange={value => {
                            setSortCriterion(value);
                            setPage(0);
                        }}
                        onDirectionChange={value => {
                            setSortDirection(value);
                            setPage(0);
                        }}
                    />

                    <button
                        type="button"
                        onClick={() => setShowFilters(current => !current)}
                        aria-expanded={showFilters}
                    >
                        ☷ Filtern {showFilters ? "⌃" : "⌄"}
                    </button>

                    {showFilters && (
                        <ItemFilter
                            items={items}
                            filters={filters}
                            onFilterChange={value => {
                                setFilters(value);
                                setPage(0);
                            }}
                        />
                    )}
                </section>

                <button
                    onClick={() => {
                        setEditingItem(null);
                        setShowForm(true);
                    }}
                >
                    + Item hinzufügen
                </button>
            </header>

            {error && (
                <p className="error-message">{error}</p>
            )}

            {showForm && (
                <div ref={formRef} className="form-container">
                    <ItemForm
                        item={editingItem ?? undefined}
                        onSave={handleSave}
                        onCancel={handleCancel}
                    />
                </div>
            )}

            <p>{items.length} Items angezeigt</p>

            {items.length === 0 ? (
                <div className="empty-state">
                    {filters.category === "all" &&
                    filters.color === "all" &&
                    filters.season === "all" &&
                    filters.occasion === "all" &&
                    filters.borrowed === "all" ? (
                        <>
                            <h2>Dein Kleiderschrank ist noch leer.</h2>
                            <p>Füge dein erstes Kleidungsstück hinzu!</p>
                        </>
                    ) : (
                        <>
                            <h2>Keine passenden Kleidungsstücke gefunden.</h2>
                            <p>Ändere deine Filter, um Items zu finden.</p>
                        </>
                    )}
                </div>
            ) : (
                <section className="item-grid">
                    {paginatedItems.map(item => (
                        <ItemCard
                            key={item.id}
                            item={item}
                            onEdit={handleEdit}
                            onDelete={handleDelete}
                        />
                    ))}
                </section>
            )}

            {totalPages > 1 && (
                <div className="item-pagination">
                    <button
                        type="button"
                        disabled={currentPage === 0}
                        onClick={() => setPage(currentPage - 1)}
                    >
                        ← Zurück
                    </button>

                    <span>
                        Seite <strong>{currentPage + 1}</strong> von {totalPages}
                    </span>

                    <button
                        type="button"
                        disabled={currentPage + 1 >= totalPages}
                        onClick={() => setPage(currentPage + 1)}
                    >
                        Weiter →
                    </button>
                </div>
            )}
        </main>
    );
}

export default MyItemsPage;