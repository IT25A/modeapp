/**
 * Beschreibt ein Kleidungsstück mit seinen Eigenschaften,
 * Kategorien, Ausleihinformationen und Bilddaten.
 */
export interface Item {
    id: number;
    name: string;
    color: string | null;
    price: number | null;
    description: string | null;
    category: string;
    subCategory: string | null;
    season: string | null;
    occasion: string | null;
    borrowed: boolean;
    borrowedUntil: string | null;
    ownerId: number;
    hasImage: boolean;
    imageUrl: string | null;
}