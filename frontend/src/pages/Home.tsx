// Startseite der Modeapp mit Informationen zu den Funktionen und Möglichkeiten der Anwendung.

const features = [
    {
        number: "01",
        icon: "👗",
        title: "Dein Kleiderschrank",
        description:
            "Behalte den Überblick über deine Kleidung. Verwalte deine Teile und entdecke neue Möglichkeiten, sie zu kombinieren.",
        link: "#/mein-kleiderschrank",
        linkText: "Zum Kleiderschrank"
    },
    {
        number: "02",
        icon: "✨",
        title: "Neue Outfit-Ideen",
        description:
            "Lass dir passende Outfits aus deinen eigenen Kleidungsstücken vorschlagen – abgestimmt auf Jahreszeit und Anlass.",
        link: "#/outfit-vorschlaege",
        linkText: "Outfits entdecken"
    },
    {
        number: "03",
        icon: "🤍",
        title: "Gemeinsam statt allein",
        description:
            "Vernetze dich mit Freunden, entdecke ihre Kleiderschränke und leiht euch gegenseitig Kleidung aus.",
        link: "#/freunde",
        linkText: "Freunde entdecken"
    }
];

/** Zeigt die Startseite mit einer Übersicht der wichtigsten Funktionen der Modeapp an. */
export default function Home() {
    return (
        <main className="home-page">
            <section className="home-hero">
                <div className="home-hero-content">
                    <span className="home-eyebrow">
                        DEIN STIL. DEINE COMMUNITY.
                    </span>

                    <h1>
                        Mehr aus deinem
                        <span> Kleiderschrank.</span>
                    </h1>

                    <p className="home-hero-description">
                        Entdecke neue Outfit-Kombinationen, organisiere
                        deine Kleidung und teile deinen Stil mit Freunden.
                        Denn manchmal braucht es nur ein neues Teil –
                        oder eine neue Idee.
                    </p>

                    <div className="home-hero-actions">
                        <a
                            href="#/outfit-vorschlaege"
                            className="home-button home-button-primary"
                        >
                            Outfits entdecken <span>→</span>
                        </a>

                        <a
                            href="#/mein-kleiderschrank"
                            className="home-button home-button-secondary"
                        >
                            Zum Kleiderschrank
                        </a>
                    </div>

                    <div className="home-hero-note">
                        <span className="home-note-icon">✳</span>
                        Weniger neu kaufen. Mehr neu kombinieren.
                    </div>
                </div>

                <div
                    className="home-hero-visual"
                    aria-label="Illustration eines digitalen Kleiderschranks"
                >
                    <div className="home-visual-circle" />

                    <div className="home-visual-label">
                        <span>YOUR DIGITAL</span>
                        <strong>WARDROBE</strong>
                    </div>

                    <div className="home-outfit-card home-outfit-card-back">
                        <span className="home-clothing-icon">🧥</span>
                        <span className="home-clothing-label">Dein Stil</span>
                    </div>

                    <div className="home-outfit-card home-outfit-card-front">
                        <span className="home-clothing-icon">👚</span>
                        <span className="home-clothing-label">Deine Auswahl</span>
                    </div>

                    <div className="home-visual-sticker">
                        <span>✦</span>
                        <strong>Mix</strong>
                        <strong>& Match</strong>
                    </div>

                    <div className="home-visual-caption">
                        <span>01 / 03</span>
                        <span>FIND YOUR STYLE</span>
                    </div>
                </div>
            </section>

            <section className="home-intro">
                <div>
                    <span className="home-eyebrow">WAS IST MODEAPP?</span>
                    <h2>
                        Dein Kleiderschrank kann
                        <span> mehr.</span>
                    </h2>
                </div>

                <p>
                    Modeapp verbindet deinen digitalen Kleiderschrank mit
                    kreativen Outfit-Ideen und deiner Freundesgruppe.
                    So wird aus Kleidung, die du bereits besitzt, immer
                    wieder etwas Neues.
                </p>
            </section>

            <section className="home-steps">
                <article className="home-step">
                    <span className="home-step-number">01</span>
                    <div className="home-step-icon">📸</div>
                    <h3>Erfassen</h3>
                    <p>
                        Füge deine Kleidungsstücke zu deinem digitalen
                        Kleiderschrank hinzu.
                    </p>
                </article>

                <article className="home-step">
                    <span className="home-step-number">02</span>
                    <div className="home-step-icon">💡</div>
                    <h3>Inspirieren lassen</h3>
                    <p>
                        Entdecke neue Kombinationen und speichere deine
                        liebsten Outfits.
                    </p>
                </article>

                <article className="home-step">
                    <span className="home-step-number">03</span>
                    <div className="home-step-icon">🫶</div>
                    <h3>Teilen</h3>
                    <p>
                        Verbinde dich mit Freunden und leiht euch
                        gegenseitig besondere Stücke aus.
                    </p>
                </article>
            </section>

            <section className="home-features">
                <div className="home-section-heading">
                    <div>
                        <span className="home-eyebrow">ALLES AN EINEM ORT</span>
                        <h2>Das kannst du mit Modeapp machen.</h2>
                    </div>

                    <p>
                        Von der Organisation bis zur Inspiration –
                        entdecke die Möglichkeiten.
                    </p>
                </div>

                <div className="home-feature-grid">
                    {features.map((feature) => (
                        <article className="home-feature-card" key={feature.number}>
                            <div className="home-feature-top">
                                <span className="home-feature-number">
                                    {feature.number}
                                </span>
                                <span className="home-feature-icon">
                                    {feature.icon}
                                </span>
                            </div>

                            <h3>{feature.title}</h3>
                            <p>{feature.description}</p>

                            <a href={feature.link}>
                                {feature.linkText} <span>→</span>
                            </a>
                        </article>
                    ))}
                </div>
            </section>

            <section className="home-community">
                <div className="home-community-decoration">✳</div>

                <div className="home-community-content">
                    <span className="home-eyebrow">
                        FASHION IS BETTER TOGETHER
                    </span>

                    <h2>
                        Dein Kleiderschrank.
                        <br />
                        Eure Möglichkeiten.
                    </h2>

                    <p>
                        Das perfekte Outfit muss nicht immer neu gekauft
                        werden. Vielleicht hat es schon jemand in deinem
                        Freundeskreis. Teile Kleidung, probiere Neues aus
                        und inspiriere dich gegenseitig.
                    </p>

                    <a
                        href="#/freunde"
                        className="home-button home-button-light"
                    >
                        Jetzt Freunde entdecken <span>→</span>
                    </a>
                </div>

                <div className="home-community-symbols" aria-hidden="true">
                    <span>👕</span>
                    <span>👖</span>
                    <span>👜</span>
                    <span>👟</span>
                </div>
            </section>

            <footer className="home-footer">
                <span>MODEAPP</span>
                <p>Mit Liebe zum Stil. Und zum Teilen.</p>
                <a href="#/">Zurück nach oben ↑</a>
            </footer>
        </main>
    );
}