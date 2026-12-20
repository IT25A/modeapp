/**
 * Stellt die Sortieroptionen für die Artikelliste bereit.
 * Ermöglicht die Auswahl eines Sortierkriteriums und der Sortierrichtung.
 */
import type {
    SortCriterion,
    SortDirection
} from "../types/SortAndFilter";

interface ItemSortProps {
    sortCriterion: SortCriterion | "";
    sortDirection: SortDirection;
    onCriterionChange: (value: SortCriterion | "") => void;
    onDirectionChange: (value: SortDirection) => void;
}

/**
 * Zeigt die Sortieroptionen an und meldet Änderungen an die übergeordnete Komponente.
 */
function ItemSort({
    sortCriterion,
    sortDirection,
    onCriterionChange,
    onDirectionChange
}: ItemSortProps) {
    return (
        <div className="sort-controls">
            <label htmlFor="sort-criterion">
                Sortieren nach
            </label>

            <select
                id="sort-criterion"
                value={sortCriterion}
                onChange={event =>
                    onCriterionChange(
                        event.target.value as SortCriterion | ""
                    )
                }
            >
                <option value="">Keine Sortierung</option>
                <option value="name">Name</option>
                <option value="category">Kategorie</option>
                <option value="color">Farbe</option>
                <option value="price">Preis</option>
            </select>

            <label htmlFor="sort-direction">
                Sortierrichtung
            </label>

            <select
                id="sort-direction"
                value={sortDirection}
                onChange={event =>
                    onDirectionChange(
                        event.target.value as SortDirection
                    )
                }
            >
                <option value="asc">Aufsteigend ↑</option>
                <option value="desc">Absteigend ↓</option>
            </select>
        </div>
    );
}

export default ItemSort;