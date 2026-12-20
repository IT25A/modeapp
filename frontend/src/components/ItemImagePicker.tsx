import { useEffect, useRef, useState } from "react";

/**
 * Eigenschaften für die Bildauswahl eines Kleidungsstücks.
 */
interface ItemImagePickerProps {
    onImageChange: (
        file: File | null,
        removeExisting?: boolean
    ) => void;
    initialImage?: string | null;
}

/**
 * Ermöglicht das Hochladen, Aufnehmen und Entfernen von Kleidungsbildern.
 * Zeigt eine Vorschau des ausgewählten oder bereits vorhandenen Bildes an.
 */
export default function ItemImagePicker({
    onImageChange,
    initialImage
}: ItemImagePickerProps) {
    const videoRef = useRef<HTMLVideoElement>(null);
    const streamRef = useRef<MediaStream | null>(null);
    const fileInputRef = useRef<HTMLInputElement>(null);
    const previewUrlRef = useRef<string | null>(null);

    const [preview, setPreview] = useState<string | null>(
        initialImage ?? null
    );
    const [cameraOpen, setCameraOpen] = useState(false);
    const [error, setError] = useState("");

    // Vorhandenes Bild aktualisieren.
    useEffect(() => {
        setPreview(initialImage ?? null);
    }, [initialImage]);

    // Kamerastream mit dem Videoelement verbinden.
    useEffect(() => {
        if (!cameraOpen || !streamRef.current) return;

        const video = videoRef.current;
        if (!video) return;

        video.srcObject = streamRef.current;
        video.play().catch(() => {
            setError("Videowiedergabe konnte nicht gestartet werden.");
        });
    }, [cameraOpen]);

    /** Erstellt eine lokale Vorschau für die ausgewählte Bilddatei. */
    function setLocalPreview(file: File) {
        if (previewUrlRef.current) {
            URL.revokeObjectURL(previewUrlRef.current);
        }

        const url = URL.createObjectURL(file);
        previewUrlRef.current = url;
        setPreview(url);
    }

    /** Beendet den Kamerastream und schließt die Kameraansicht. */
    function stopCamera() {
        streamRef.current?.getTracks().forEach(track => {
            track.stop();
        });

        streamRef.current = null;

        if (videoRef.current) {
            videoRef.current.srcObject = null;
        }

        setCameraOpen(false);
    }

    /** Öffnet die Gerätekamera und behandelt fehlende Berechtigungen. */
    async function openCamera() {
        setError("");

        if (!navigator.mediaDevices?.getUserMedia) {
            setError("Dein Browser unterstützt den Kamerazugriff nicht.");
            return;
        }

        try {
            const stream = await navigator.mediaDevices.getUserMedia({
                video: {
                    facingMode: "user"
                },
                audio: false
            });

            streamRef.current = stream;

            // Erst rendern, danach das Video verbinden.
            setCameraOpen(true);
        } catch {
            setError(
                "Kamera konnte nicht geöffnet werden. Bitte prüfe die Berechtigungen."
            );
        }
    }

    /** Prüft die ausgewählte Datei und übernimmt sie als Vorschau. */
    function handleFileChange(
        event: React.ChangeEvent<HTMLInputElement>
    ) {
        const file = event.target.files?.[0];
        if (!file) return;

        const allowedTypes = [
            "image/jpeg",
            "image/png",
            "image/webp"
        ];

        if (!allowedTypes.includes(file.type)) {
            setError("Bitte JPEG, PNG oder WebP auswählen.");
            event.target.value = "";
            return;
        }

        if (file.size > 5 * 1024 * 1024) {
            setError("Das Bild darf maximal 5 MB groß sein.");
            event.target.value = "";
            return;
        }

        setError("");
        setLocalPreview(file);
        onImageChange(file, false);
        stopCamera();
    }

    /** Nimmt ein Foto über die Kamera auf und erstellt daraus eine Bilddatei. */
    function takePhoto() {
        const video = videoRef.current;
        if (!video || !video.videoWidth) return;

        const canvas = document.createElement("canvas");
        canvas.width = video.videoWidth;
        canvas.height = video.videoHeight;

        const context = canvas.getContext("2d");
        if (!context) return;

        context.drawImage(
            video,
            0,
            0,
            canvas.width,
            canvas.height
        );

        canvas.toBlob(blob => {
            if (!blob) {
                setError("Foto konnte nicht erstellt werden.");
                return;
            }

            const file = new File(
                [blob],
                `item-${Date.now()}.jpg`,
                { type: "image/jpeg" }
            );

            setError("");
            setLocalPreview(file);
            onImageChange(file, false);
            stopCamera();
        }, "image/jpeg", 0.9);
    }

    /** Entfernt das aktuelle Bild und gibt die zugehörigen Ressourcen frei. */
    /**
 * Entfernt das aktuelle Bild aus der Vorschau und meldet
 * dem übergeordneten Formular die gewünschte Bildentfernung.
 */
    function removeImage() {
        if (previewUrlRef.current) {
            URL.revokeObjectURL(previewUrlRef.current);
            previewUrlRef.current = null;
        }

        setPreview(null);

        // Kein neues Bild auswählen und das vorhandene Bild entfernen.
        onImageChange(null, true);

        // Dateiauswahl zurücksetzen.
        if (fileInputRef.current) {
            fileInputRef.current.value = "";
        }

        // Eine eventuell geöffnete Kamera schließen.
        stopCamera();

        setError("");
    }

    // Ressourcen beim Verlassen der Komponente freigeben.
    useEffect(() => {
        return () => {
            streamRef.current?.getTracks().forEach(
                track => track.stop()
            );

            if (previewUrlRef.current) {
                URL.revokeObjectURL(previewUrlRef.current);
            }
        };
    }, []);

    return (
        <section className="item-image-picker">
            <h3>Bild des Kleidungsstücks</h3>

            {preview ? (
                <img
                    src={preview}
                    alt="Vorschau des Kleidungsstücks"
                    className="item-image-preview"
                />
            ) : (
                <p>Noch kein Bild ausgewählt.</p>
            )}

            <label>
                Eigenes Bild hochladen
                <input
                    ref={fileInputRef}
                    type="file"
                    accept="image/jpeg,image/png,image/webp"
                    onChange={handleFileChange}
                />
            </label>

            <div className="item-image-actions">
                <button
                    type="button"
                    onClick={openCamera}
                    disabled={cameraOpen}
                >
                    Kamera öffnen
                </button>

                <button
                    type="button"
                    onClick={removeImage}
                >
                    Bild entfernen
                </button>
            </div>

            {cameraOpen && (
                <div className="item-camera">
                    <video
                        ref={videoRef}
                        autoPlay
                        playsInline
                        muted
                    />

                    <button
                        type="button"
                        onClick={takePhoto}
                    >
                        Foto aufnehmen
                    </button>

                    <button
                        type="button"
                        onClick={stopCamera}
                    >
                        Kamera schließen
                    </button>
                </div>
            )}

            {error && (
                <p className="error-message">{error}</p>
            )}
        </section>
    );
}