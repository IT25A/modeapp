import { useEffect, useRef, useState } from "react";
// Aufbau eines Zitats
interface Quote {
    id: number;
    quote: string;
    author: string;
}
//Spiegel anzeigen mit Kamera oeffnen
export default function Spiegel() {
    const videoRef = useRef<HTMLVideoElement>(null);
    const streamRef = useRef<MediaStream | null>(null);
    // Speichert das aktuell angezeigte Zitat
    const [quote, setQuote] = useState<Quote | null>(null);

    const [status, setStatus] = useState<"aus" | "startet" | "an">("aus");
    const [meldung, setMeldung] = useState("");

    /** Lädt ein zufälliges Zitat aus der JSON-Datei. */
    async function loadQuote(): Promise<Quote | null> {
        try {
            const response = await fetch('/data/quotes.json');

            if (!response.ok) {
                throw new Error('Zitate konnten nicht geladen werden.');
            }

            const data: Quote[] = await response.json();

            if (data.length > 0) {
                const randomIndex = Math.floor(Math.random() * data.length);
                return data[randomIndex];
            }
        } catch {
            console.error('Zitate konnten nicht geladen werden.');
        }

        return null;
    }

    async function kameraOeffnen() {
        setStatus("startet");
        setMeldung("");

        try {
            const stream = await navigator.mediaDevices.getUserMedia({
                video: true,
                audio: false,
            });

            if (!videoRef.current) {
                stream.getTracks().forEach(track => track.stop());
                return;
            }

            streamRef.current = stream;
            videoRef.current.srcObject = stream;
            setStatus("an");
        } catch {
            setMeldung(
                "Kamera konnte nicht geöffnet werden. Prüfe die Kameraberechtigung."
            );
            setStatus("aus");
        }
    }

    function kameraSchliessen() {
        streamRef.current?.getTracks().forEach(track => track.stop());
        streamRef.current = null;

        if (videoRef.current) {
            videoRef.current.srcObject = null;
        }

        setStatus("aus");
    }

    // Kamera ausschalten, wenn Home verlassen wird
    useEffect(() => {
        return () => {
            streamRef.current?.getTracks().forEach(track => track.stop());
        };
    }, []);
    // Lädt ein Zitat beim Öffnen der Spiegelseite
    useEffect(() => {
        loadQuote().then(data => {
            if (data) setQuote(data);
        });
    }, []);

    
    return (
        <main className="spiegel-page">

            <section className="spiegel-camera-section">
                <h2>Dein Spiegel</h2>

                <video
                    ref={videoRef}
                    autoPlay
                    playsInline
                    muted
                />

                <div className="spiegel-camera-actions">
                    <button
                        onClick={kameraOeffnen}
                        disabled={status !== "aus"}
                    >
                        Kamera öffnen
                    </button>

                    <button
                        className="spiegel-button-secondary"
                        onClick={kameraSchliessen}
                        disabled={status !== "an"}
                    >
                        Kamera schließen
                    </button>
                </div>
            </section>

            <section className="spiegel-quote-section">
                

                {quote && (
                    <blockquote>
                        <p>„{quote.quote}“</p>
                        <footer>– {quote.author}</footer>
                    </blockquote>
                )}

                <button onClick={() => {
                    loadQuote().then(data => {
                        if (data) setQuote(data);
                    });
                }}>
                    Neues Zitat
                </button>
            </section>

            {meldung && (
                <p className="spiegel-message">
                    {meldung}
                </p>
            )}

        </main>
    );

}