/**
 * Komponente zur Darstellung eines Kleidungsstücks.
 *
 * Zeigt die wichtigsten Informationen eines Items einschließlich Bild,
 * Beschreibung, Preis und Verfügbarkeitsstatus an. Ermöglicht optional
 * das Bearbeiten und Löschen sowie das Einbinden zusätzlicher Inhalte.
 */

import type { Item } from "../types/Item";
import { useEffect, useState } from "react";
import type { ReactNode } from "react";
import { getItemImage } from "../api/items";
import {
    getCategoryLabel,
    getSubCategoryLabel,
    getSeasonLabel,
    getOccasionLabel
} from "../constants/itemOptions";

interface ItemCardProps {
    item: Item;
    onEdit?: (item: Item) => void;
    onDelete?: (id: number) => void;
    readOnly?: boolean;
    footer?: ReactNode;
}

/**
 * Rendert eine Karte mit den Informationen eines Items.
 *
 * @param item Anzuzeigendes Item
 * @param onEdit Callback zum Bearbeiten des Items
 * @param onDelete Callback zum Löschen des Items
 * @param readOnly Deaktiviert die Bearbeitungs- und Löschfunktionen
 * @param footer Optionaler zusätzlicher Inhalt am unteren Kartenrand
 * @returns Item-Karte mit Informationen und optionalen Aktionen
 */
function ItemCard({
    item,
    onEdit,
    onDelete,
    readOnly = false,
    footer
}: ItemCardProps) {
    const [imageSrc, setImageSrc] = useState<string | null>(null);

    // Lädt das Item-Bild und gibt die erzeugte Objekt-URL beim Aufräumen frei.
    useEffect(() => {
        let objectUrl: string | null = null;
        let cancelled = false;

        if (!item.hasImage) {
            setImageSrc(null);
            return;
        }

        getItemImage(item.id)
            .then(blob => {
                if (cancelled) return;

                objectUrl = URL.createObjectURL(blob);
                setImageSrc(objectUrl);
            })
            .catch(() => {
                if (!cancelled) {
                    setImageSrc(null);
                }
            });

        return () => {
            cancelled = true;

            if (objectUrl) {
                URL.revokeObjectURL(objectUrl);
            }
        };
    }, [item.id, item.hasImage]);

    return (
        <article className="item-card">
            <div className="item-card-image">
                {imageSrc ? (
                    <img
                        src={imageSrc}
                        alt={item.name}
                        loading="lazy"
                    />
                ) : (
                    <span>
                        {item.hasImage
                            ? "Bild wird geladen ..."
                            : "Kein Bild vorhanden"}
                    </span>
                )}
            </div>

            <div className="item-card-content">
                <h3>{item.name}</h3>

                <p>
                    {getCategoryLabel(item.category)}
                    {item.subCategory &&
                        ` · ${getSubCategoryLabel(item.subCategory, item.category)}`}
                </p>

                <div className="item-details">
                    <span>
                        Farbe: {item.color ?? "Keine Angabe"}
                    </span>

                    <span>
                        Preis: {item.price != null
                            ? `${item.price.toFixed(2)} €`
                            : "Keine Angabe"}
                    </span>
                </div>

                <p className="item-description">
                    {item.description ?? "Keine Beschreibung"}
                </p>

                <span className={item.borrowed ? "borrowed" : "available"}>
                    {item.borrowed ? "Verliehen" : "Verfügbar"}
                </span>

                {!readOnly && (onEdit || onDelete) && (
                    <div className="item-actions">
                        {onEdit && (
                            <button
                                type="button"
                                onClick={() => onEdit(item)}
                            >
                                Bearbeiten
                            </button>
                        )}

                        {onDelete && (
                            <button
                                type="button"
                                className="delete-button"
                                onClick={() => onDelete(item.id)}
                            >
                                Löschen
                            </button>
                        )}
                    </div>
                )}

                {footer && (
                    <div className="item-card-footer">
                        {footer}
                    </div>
                )}
            </div>
        </article>
    );
}

export default ItemCard;