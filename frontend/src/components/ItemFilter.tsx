/**
 * Komponente zum Filtern der Items im Kleiderschrank.
 *
 * Stellt Filter für Kategorie, Farbe, Jahreszeit, Anlass und
 * Ausleihstatus bereit. Die verfügbaren Filteroptionen werden
 * anhand der vorhandenen Items ermittelt.
 */

import type { Item } from "../types/Item";
import type { ItemFilters } from "../types/SortAndFilter";
import {
    getCategoryLabel,
    getSeasonLabel,
    getOccasionLabel
} from "../constants/itemOptions";

interface ItemFilterProps {
    items: Item[];
    filters: ItemFilters;
    onFilterChange: (filters: ItemFilters) => void;
}

/**
 * Rendert die Filteroptionen und übergibt Änderungen an die übergeordnete Komponente.
 *
 * @param items Vorhandene Items zur Ermittlung der Filteroptionen
 * @param filters Aktuell ausgewählte Filter
 * @param onFilterChange Callback bei Änderungen der Filter
 * @returns Filterbereich für die Items
 */
function ItemFilter({
    items,
    filters,
    onFilterChange
}: ItemFilterProps) {

    // Aktualisiert einen Filter und übernimmt die übrigen Einstellungen.
    function updateFilter<K extends keyof ItemFilters>(
        key: K,
        value: ItemFilters[K]
    ) {
        onFilterChange({
            ...filters,
            [key]: value
        });
    }

    const categories = [...new Set(
        items.map(item => item.category)
    )].sort();

    const colors = [...new Set(
        items
            .map(item => item.color)
            .filter((value): value is string => value !== null)
    )].sort();

    const seasons = [...new Set(
        items
            .map(item => item.season)
            .filter((value): value is string => value !== null)
    )].sort();

    const occasions = [...new Set(
        items
            .map(item => item.occasion)
            .filter((value): value is string => value !== null)
    )].sort();

    return (
        <div className="filter-panel">
            <label>
                Kategorie
                <select
                    value={filters.category}
                    onChange={event =>
                        updateFilter("category", event.target.value)
                    }
                >
                    <option value="all">Alle Kategorien</option>
                    {categories.map(category => (
                        <option key={category} value={category}>
                            {getCategoryLabel(category)}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Farbe
                <select
                    value={filters.color}
                    onChange={event =>
                        updateFilter("color", event.target.value)
                    }
                >
                    <option value="all">Alle Farben</option>
                    {colors.map(color => (
                        <option key={color} value={color}>
                            {color}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Jahreszeit
                <select
                    value={filters.season}
                    onChange={event =>
                        updateFilter("season", event.target.value)
                    }
                >
                    <option value="all">Alle Jahreszeiten</option>
                    {seasons.map(season => (
                            <option key={season} value={season}>
                                {getSeasonLabel(season)}
                            </option>
                    ))}
                </select>
            </label>

            <label>
                Anlass
                <select
                    value={filters.occasion}
                    onChange={event =>
                        updateFilter("occasion", event.target.value)
                    }
                >
                    <option value="all">Alle Anlässe</option>
                    {occasions.map(occasion => (
                        <option key={occasion} value={occasion}>
                            {getOccasionLabel(occasion)}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Geliehen
                <select
                    value={filters.borrowed}
                    onChange={event =>
                        updateFilter(
                            "borrowed",
                            event.target.value as ItemFilters["borrowed"]
                        )
                    }
                >
                    <option value="all">Alle</option>
                    <option value="yes">Nur geliehene</option>
                    <option value="no">Nicht geliehene</option>
                </select>
            </label>
        </div>
    );
}

export default ItemFilter;