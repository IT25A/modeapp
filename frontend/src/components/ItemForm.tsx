/**
 * Formular zum Erstellen und Bearbeiten von Kleidungsstücken.
 *
 * Ermöglicht die Eingabe der Item-Daten sowie das Hinzufügen,
 * Austauschen und Entfernen eines Bildes. Die eingegebenen Daten
 * werden über den onSave-Callback an die übergeordnete Komponente übergeben.
 */

import { useEffect, useState, useRef } from "react";
import type { FormEvent } from "react";
import { getItemImage } from "../api/items";
import type { Item } from "../types/Item";
import type { ItemInput } from "../api/items";
import ItemImagePicker from "./ItemImagePicker";

import {
    colorOptions,
    categoryOptions,
    subCategoryOptions,
    seasonOptions,
    occasionOptions,
} from "../constants/itemOptions";

interface ItemFormProps {
    item?: Item;
    onSave: (data: ItemInput) => Promise<void>;
    onCancel: () => void;
    initialImage?: string | null;
}

/**
 * Rendert das Formular zum Erstellen oder Bearbeiten eines Items.
 *
 * @param item Optionales Item, dessen Daten bearbeitet werden
 * @param onSave Callback zum Speichern der Item-Daten
 * @param onCancel Callback zum Abbrechen der Eingabe
 * @param initialImage Optionales Bild für die initiale Darstellung
 * @returns Formular mit Eingabefeldern und Bildauswahl
 */
function ItemForm({ item, onSave, onCancel }: ItemFormProps) {
    const [name, setName] = useState(item?.name ?? "");
    const [color, setColor] = useState(item?.color ?? "");
    const [price, setPrice] = useState(
        item?.price != null ? String(item.price) : ""
    );
    const [description, setDescription] = useState(
        item?.description ?? ""
    );
    const [category, setCategory] = useState(item?.category ?? "");
    const [subCategory, setSubCategory] = useState(
        item?.subCategory ?? ""
    );
    const [season, setSeason] = useState(item?.season ?? "");
    const [occasion, setOccasion] = useState(item?.occasion ?? "");

    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [image, setImage] = useState<File | null>(null);
    const [removeImage, setRemoveImage] = useState(false);
    const requestIdRef = useRef(0);

    const [existingImage, setExistingImage] =
        useState<string | null>(null);
    const objectUrlRef = useRef<string | null>(null);

    const availableSubCategories =
        category in subCategoryOptions
            ? subCategoryOptions[category as keyof typeof subCategoryOptions]
            : [];

    // Lädt das vorhandene Bild und gibt die erzeugte Objekt-URL beim Aufräumen frei.
    // Lädt das vorhandene Bild und gibt die erzeugte Objekt-URL beim Aufräumen frei.
    useEffect(() => {
        const requestId = ++requestIdRef.current;

        async function loadExistingImage() {
            if (!item?.hasImage) {
                setExistingImage(null);
                return;
            }

            try {
                const blob = await getItemImage(item.id);

                if (requestIdRef.current !== requestId) return;

                const objectUrl = URL.createObjectURL(blob);
                objectUrlRef.current = objectUrl;

                setExistingImage(objectUrl);
            } catch {
                if (requestIdRef.current === requestId) {
                    setExistingImage(null);
                }
            }
        }

        void loadExistingImage();

        return () => {
            requestIdRef.current++;

            if (objectUrlRef.current) {
                URL.revokeObjectURL(objectUrlRef.current);
                objectUrlRef.current = null;
            }
        };
    }, [item?.id, item?.hasImage]);

    /**
     * Verarbeitet die Formularübermittlung und übergibt die Daten zum Speichern.
     *
     * @param e Submit-Ereignis des Formulars
     */
    async function handleSubmit(e: FormEvent<HTMLFormElement>) {
        e.preventDefault();

        setSaving(true);
        setError(null);

        try {
            await onSave({
                name,
                color: color || null,
                price: price === "" ? null : Number(price),
                description: description || null,
                category: category || null,
                subCategory: subCategory || null,
                season: season || null,
                occasion: occasion || null,
                image,
                removeImage
            });
        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Speichern fehlgeschlagen. Gib in allen Feldern etwas an oder versuche es später erneut."
            );
        } finally {
            setSaving(false);
        }
    }

    return (
        <form className="item-form" onSubmit={handleSubmit}>
            <h2>{item ? "Item bearbeiten" : "Neues Item hinzufügen"}</h2>

            <label>
                Name *
                <input
                    value={name}
                    onChange={e => setName(e.target.value)}
                    required
                />
            </label>

            <label>
                Preis in €
                <input
                    type="number"
                    min="0"
                    step="0.01"
                    value={price}
                    onChange={e => setPrice(e.target.value)}
                />
            </label>

            <label>
                Farbe
                <select
                    value={color}
                    onChange={e => setColor(e.target.value)}
                >
                    <option value="">Farbe auswählen</option>
                    {colorOptions.map(colorOption => (
                        <option key={colorOption} value={colorOption}>
                            {colorOption}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Kategorie *
                <select
                    value={category}
                    onChange={e => setCategory(e.target.value)}
                >
                    <option value="">Kategorie auswählen</option>
                    {categoryOptions.map(option => (
                        <option key={option.value} value={option.value}>
                            {option.label}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Unterkategorie *
                <select
                    value={subCategory}
                    onChange={e => setSubCategory(e.target.value)}
                    disabled={!category}
                >
                    <option value="">Unterkategorie auswählen</option>

                    {availableSubCategories.map(option => (
                        <option key={option.value} value={option.value}>
                            {option.label}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Jahreszeit
                <select
                    value={season}
                    onChange={e => setSeason(e.target.value)}
                >
                    <option value="">Jahreszeit auswählen</option>
                    {seasonOptions.map(option => (
                        <option key={option.value} value={option.value}>
                            {option.label}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Anlass
                <select
                    value={occasion}
                    onChange={e => setOccasion(e.target.value)}
                >
                    <option value="">Anlass auswählen</option>
                    {occasionOptions.map(option => (
                        <option key={option.value} value={option.value}>
                            {option.label}
                        </option>
                    ))}
                </select>
            </label>

            <label>
                Beschreibung
                <textarea
                    value={description}
                    onChange={e => setDescription(e.target.value)}
                    maxLength={1000}
                />
            </label>

            <ItemImagePicker
                key={existingImage ?? "no-image"}
                initialImage={existingImage}
                onImageChange={(file, shouldRemove) => {
                    setImage(file);
                    setRemoveImage(shouldRemove === true);

                    if (shouldRemove) {
                        setExistingImage(null);
                    }
                }}
            />

            {error && <p className="error-message">{error}</p>}

            <div className="form-buttons">
                <button type="submit" disabled={saving}>
                    {saving
                        ? "Wird gespeichert ..."
                        : item
                            ? "Änderungen speichern"
                            : "Item erstellen"}
                </button>

                <button
                    type="button"
                    onClick={onCancel}
                    disabled={saving}
                >
                    Abbrechen
                </button>
            </div>
        </form>
    );
}

export default ItemForm;