
import { useEffect, useRef, useState } from "react";

interface ItemImagePickerProps {
    onImageChange: (file: File | null) => void;
    initialImage?: string | null;
}

export default function ItemImagePicker({
    onImageChange,
    initialImage
}: ItemImagePickerProps) {

    const videoRef = useRef<HTMLVideoElement>(null);
    const streamRef = useRef<MediaStream | null>(null);
    const fileInputRef = useRef<HTMLInputElement>(null);

    const [preview, setPreview] = useState<string | null>(
        initialImage ?? null
    );

    const [cameraOpen, setCameraOpen] = useState(false);
    const [error, setError] = useState("");

    function stopCamera() {
        streamRef.current?.getTracks().forEach(track => track.stop());
        streamRef.current = null;

        if (videoRef.current) {
            videoRef.current.srcObject = null;
        }

        setCameraOpen(false);
    }

    async function openCamera() {
        setError("");

        try {
            const stream =
                await navigator.mediaDevices.getUserMedia({
                    video: {
                        facingMode: "user"
                    },
                    audio: false
                });

            streamRef.current = stream;

            if (videoRef.current) {
                videoRef.current.srcObject = stream;
                await videoRef.current.play();
                setCameraOpen(true);
            }

        } catch {
            setError(
                "Kamera konnte nicht geöffnet werden. Bitte prüfe die Berechtigungen."
            );
        }
    }

    function handleFileChange(
        event: React.ChangeEvent<HTMLInputElement>
    ) {
        const file = event.target.files?.[0];

        if (!file) return;

        if (!["image/jpeg", "image/png", "image/webp"].includes(file.type)) {
            setError("Bitte JPEG, PNG oder WebP auswählen.");
            return;
        }

        if (file.size > 5 * 1024 * 1024) {
            setError("Das Bild darf maximal 5 MB groß sein.");
            return;
        }

        setError("");

        setPreview(URL.createObjectURL(file));
        onImageChange(file);

        stopCamera();
    }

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

            setPreview(URL.createObjectURL(file));
            onImageChange(file);
            stopCamera();

        }, "image/jpeg", 0.9);
    }

    function removeImage() {
        setPreview(null);
        onImageChange(null);

        if (fileInputRef.current) {
            fileInputRef.current.value = "";
        }
    }

    useEffect(() => {
        return () => {
            streamRef.current?.getTracks().forEach(
                track => track.stop()
            );
        };
    }, []);

    return (
        <section className="item-image-picker">

            <h3>Bild des Kleidungsstücks</h3>

            {preview && (
                <img
                    src={preview}
                    alt="Vorschau des Kleidungsstücks"
                    className="item-image-preview"
                />
            )}

            <input
                ref={fileInputRef}
                type="file"
                accept="image/jpeg,image/png,image/webp"
                onChange={handleFileChange}
            />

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
