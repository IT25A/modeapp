/**
 * Einstiegspunkt der Anwendung. Bindet die React-App in das HTML-Element
 * mit der ID "root" ein und lädt die globalen SCSS-Styles.
 */
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import "./styles/main.scss";
import App from "./App.tsx";

createRoot(document.getElementById("root")!).render(
    <StrictMode>
        <App />
    </StrictMode>
);