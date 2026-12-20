/**
 * Legt fest, nach welchem Kriterium Kleidungsstücke sortiert werden können.
 */
export type SortCriterion =
    | "name"
    | "category"
    | "color"
    | "price";

/**
 * Gibt die Sortierrichtung an.
 */
export type SortDirection = "asc" | "desc";

/**
 * Enthält die Filtereinstellungen für die Kleidungsstücke.
 */
export interface ItemFilters {
    category: string;
    color: string;
    season: string;
    occasion: string;
    borrowed: "all" | "yes" | "no";
}