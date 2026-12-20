/**
 * Enthält Hilfsfunktionen zur Vereinheitlichung von Farbangaben
 * und zur Prüfung der Farbharmonie zwischen zwei Farben.
 */
const neutralColors = new Set([
    'black', 'white', 'gray', 'beige', 'cream'
]);

const colorAliases: Record<string, string> = {
    schwarz: 'black',
    weiß: 'white',
    weiss: 'white',
    grau: 'gray',
    grey: 'gray',
    rot: 'red',
    blau: 'blue',
    grün: 'green',
    gruen: 'green',
    gelb: 'yellow',
    braun: 'brown',
    rosa: 'pink',
    lila: 'purple',
    violett: 'purple',
    creme: 'cream',
    golden: 'gold',
    silber: 'silver'
};

/**
 * Vereinheitlicht deutsche und englische Farbbezeichnungen.
 * @param color Die zu normalisierende Farbe.
 * @returns Die vereinheitlichte Farbbezeichnung.
 */
export function normalizeColor(color: string | null): string {
    const normalized = color?.trim().toLowerCase() ?? '';

    return colorAliases[normalized] ?? normalized;
}

/**
 * Prüft anhand einfacher Farbregeln, ob zwei Farben harmonieren.
 * @param first Erste Farbe.
 * @param second Zweite Farbe.
 * @returns true, wenn die Farben als harmonisch gelten.
 */
export function colorsMatch(
    first: string | null,
    second: string | null
): boolean {
    const color1 = normalizeColor(first);
    const color2 = normalizeColor(second);

    return !color1 ||
        !color2 ||
        color1 === color2 ||
        neutralColors.has(color1) ||
        neutralColors.has(color2);
}