import { colorsMatch, normalizeColor } from '../constants/colorRules';

interface OutfitItem {
    id: number;
    name: string;
    color: string | null;
}

interface OutfitCheckProps {
    items: OutfitItem[];
    itemIds: number[];
}

/** Bewertet die Farbharmonie einer gespeicherten Kombination. */
export default function OutfitCheck({
                                        items,
                                        itemIds
                                    }: OutfitCheckProps) {

    const outfitItems = items.filter(item =>
        itemIds.includes(item.id)
    );

    const coloredItems = outfitItems.filter(item =>
        normalizeColor(item.color) !== ''
    );

    const conflicts: string[] = [];

    // Vergleicht jedes Kleidungsstück mit allen anderen
    for (let i = 0; i < coloredItems.length; i++) {
        for (let j = i + 1; j < coloredItems.length; j++) {

            const first = coloredItems[i];
            const second = coloredItems[j];

            if (!colorsMatch(first.color, second.color)) {
                conflicts.push(
                    `${first.name} (${first.color}) + ` +
                    `${second.name} (${second.color})`
                );
            }
        }
    }

    const hasConflicts = conflicts.length > 0;

    const incomplete =
        coloredItems.length < 2 ||
        coloredItems.length !== itemIds.length;

    return (
        <section style={{
            backgroundColor: hasConflicts
                ? '#fff4df'
                : incomplete ? '#f3f4f6' : '#e8f5e9',
            color: '#333',
            borderRadius: '12px',
            padding: '16px',
            margin: '16px 0',
            textAlign: 'left'
        }}>

            <strong> Outfit Check 🪄 </strong>

            {hasConflicts ? (
                <>
                    <h3 style={{ color: 'inherit' }}> Mutiger Farbmix! 🤔 </h3>

                    <p>
                        Einige deiner Farben erzeugen einen
                        starken Kontrast.
                    </p>

                    <ul>
                        {conflicts.map((conflict, index) => (
                            <li key={index}>{conflict}</li>
                        ))}
                    </ul>

                    <p>
                        💡 Style-Tipp: Probiere Schwarz, Weiß
                        oder Beige als neutrale Alternative.
                    </p>

                    <p>
                        Bist du dir bei diesem Look sicher?
                        Dein Stil, deine Entscheidung!
                    </p>
                </>
            ) : incomplete ? (
                <p>
                    ⚪ Eine vollständige Farbbewertung ist
                    noch nicht möglich.
                </p>
            ) : (
                <>
                    <h3 style={{ color: 'inherit' }}> Harmonischer Look! 💚 👌</h3>
                    <p>
                        Deine Farben passen nach unseren
                        Farbregeln gut zusammen.
                    </p>

                    <p>Dieses Outfit kann sich sehen lassen! </p>
                </>
            )}

        </section>
    );
}