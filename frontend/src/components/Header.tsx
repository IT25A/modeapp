import '../../navi.css';

export default function Header() {

    return (
        <header>
            <nav className="navbar">

                <div className="navbar-logo">
                    Modeapp
                </div>

                <div className="navlinks">
                    <ul>
                        <li>
                            <a href="#/">Home</a>
                        </li>

                        <li>
                            <a href="#/mein-kleiderschrank">Mein Kleiderschrank</a>
                        </li>

                        <li>
                            <a href="#/outfit-vorschlaege">
                                Vorschläge für Outfits
                            </a>
                        </li>

                        <li>
                            <a href="#/meine-kombinationen">
                                gespeicherte Vorschläge
                            </a>
                        </li>

                        <li>
                            <a href="#/eigene-kombination">eigene Kombi hinterlegen</a>
                        </li>

                        <li>
                            <a href="#">Beratung</a>
                        </li>

                        <li>
                            <a href="#">Freunde adden</a>
                        </li>

                        <li>
                            <a href="#/spiegel">Spiegel</a>
                        </li>
                    </ul>
                </div>

            </nav>
        </header>
    );
}