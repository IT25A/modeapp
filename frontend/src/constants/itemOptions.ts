/**
 * Enthält die Auswahlmöglichkeiten für Farben, Kategorien,
 * Unterkategorien, Jahreszeiten und Anlässe.
 */
export const colorOptions = [
    "Schwarz",
    "Weiß",
    "Grau",
    "Beige",
    "Braun",
    "Rot",
    "Rosa",
    "Orange",
    "Gelb",
    "Grün",
    "Blau",
    "Lila",
    "Pink",
    "Gold",
    "Silber",
    "Mehrfarbig",
];

export const categoryOptions = [
    { value: "TOP", label: "Oberteil" },
    { value: "BOTTOM", label: "Unterteil" },
    { value: "FULL_BODY", label: "Ganzkörper" },
    { value: "SHOES", label: "Schuhe" },
    { value: "JEWELRY", label: "Schmuck" },
    { value: "ACCESSORIES", label: "Accessoires" },
];

export const subCategoryOptions = {
    TOP: [
        { value: "SHIRT", label: "T-Shirt" },
        { value: "TOP", label: "Top" },
        { value: "BLOUSE", label: "Bluse" },
        { value: "SWEATER", label: "Pullover" },
        { value: "HOODIE", label: "Hoodie" },
    ],
    BOTTOM: [
        { value: "TROUSERS", label: "Hose" },
        { value: "JEANS", label: "Jeans" },
        { value: "SKIRT", label: "Rock" },
    ],
    FULL_BODY: [
        { value: "DRESS", label: "Kleid" },
        { value: "JUMPSUIT", label: "Jumpsuit" },
    ],
    SHOES: [
        { value: "SNEAKERS", label: "Sneaker" },
        { value: "BOOTS", label: "Stiefel" },
        { value: "SANDALS", label: "Sandalen" },
        { value: "FLIP_FLOPS", label: "Flip-Flops" },
    ],
    JEWELRY: [
        { value: "BRACELET", label: "Armband" },
        { value: "NECKLACE", label: "Halskette" },
        { value: "EARRINGS", label: "Ohrringe" },
    ],
    ACCESSORIES: [
        { value: "BELT", label: "Gürtel" },
        { value: "SCARF", label: "Schal" },
        { value: "HAT", label: "Hut / Mütze" },
        { value: "CLOTH", label: "Tuch" },
    ],
};

export const seasonOptions = [
    { value: "SPRING", label: "Frühling" },
    { value: "SUMMER", label: "Sommer" },
    { value: "AUTUMN", label: "Herbst" },
    { value: "WINTER", label: "Winter" },
    { value: "ALL_SEASONS", label: "Alle Jahreszeiten" },
    { value: "MODERATE", label: "Übergangszeit" },
];

export const occasionOptions = [
    { value: "UNI", label: "Universität" },
    { value: "DATE", label: "Date" },
    { value: "PARTY", label: "Party" },
    { value: "WORK", label: "Arbeit" },
    { value: "OUTDOOR", label: "Outdoor" },
    { value: "SPORT", label: "Sport" },
    { value: "FORMAL", label: "Formell" },
];

/**
 * Gibt die deutsche Bezeichnung einer Kategorie zurück.
 */
export function getCategoryLabel(value: string | null | undefined): string {
    return categoryOptions.find(option => option.value === value)?.label ?? value ?? "";
}

/**
 * Gibt die deutsche Bezeichnung einer Unterkategorie zurück.
 */
export function getSubCategoryLabel(
    value: string | null | undefined,
    category?: string
): string {
    if (!value) return "";

    const options = category && category in subCategoryOptions
        ? subCategoryOptions[category as keyof typeof subCategoryOptions]
        : Object.values(subCategoryOptions).flat();

    return options.find(option => option.value === value)?.label ?? value;
}

/**
 * Gibt die deutsche Bezeichnung einer Jahreszeit zurück.
 */
export function getSeasonLabel(value: string | null | undefined): string {
    return seasonOptions.find(option => option.value === value)?.label ?? value ?? "";
}

/**
 * Gibt die deutsche Bezeichnung eines Anlasses zurück.
 */
export function getOccasionLabel(value: string | null | undefined): string {
    return occasionOptions.find(option => option.value === value)?.label ?? value ?? "";
}