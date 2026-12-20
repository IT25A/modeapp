/**
 * Ermöglicht das Verwalten von Freundschaften.
 * Benutzer können nach anderen Benutzern suchen, Freundschaftsanfragen
 * versenden, annehmen oder ablehnen und bestehende Freunde entfernen.
 */
import { useEffect, useState } from "react";
import type { FormEvent } from "react";

import type { Friend, FriendshipRequest } from "../api/friends";

import {
    getFriends,
    getFriendships,
    getReceivedFriendRequests,
    getSentFriendRequests,
    sendFriendRequest,
    acceptFriendRequest,
    rejectFriendRequest,
    removeFriend
} from "../api/friends";

import {
    searchUsers,
    type SearchUser
} from "../api/users";

/**
 * Zeigt die Freundesliste, Benutzersuche und Freundschaftsanfragen an.
 * Lädt die benötigten Daten aus der API und verarbeitet alle Freundschaftsaktionen.
 */
export default function FriendsPage() {
    const [activeTab, setActiveTab] = useState<
        "friends" | "search" | "requests"
    >("friends");

    const [friends, setFriends] = useState<Friend[]>([]);
    const [friendships, setFriendships] = useState<FriendshipRequest[]>([]);
    const [receivedRequests, setReceivedRequests] = useState<FriendshipRequest[]>([]);
    const [sentRequests, setSentRequests] = useState<FriendshipRequest[]>([]);

    const [search, setSearch] = useState("");
    const [searchResults, setSearchResults] = useState<SearchUser[]>([]);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    /**
     * Lädt alle Freundschaftsdaten parallel aus der API.
     * Aktualisiert die entsprechenden Zustände und behandelt Ladefehler.
     */
    async function loadData() {
        try {
            const [
                loadedFriends,
                loadedFriendships,
                loadedReceivedRequests,
                loadedSentRequests
            ] = await Promise.all([
                getFriends(),
                getFriendships(),
                getReceivedFriendRequests(),
                getSentFriendRequests()
            ]);

            setFriends(loadedFriends);
            setFriendships(loadedFriendships);
            setReceivedRequests(loadedReceivedRequests);
            setSentRequests(loadedSentRequests);

        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Freundschaftsdaten konnten nicht geladen werden."
            );
        } finally {
            setLoading(false);
        }
    }

    // Lädt die Freundschaftsdaten beim Öffnen der Seite
    useEffect(() => {
        const timeoutId = window.setTimeout(() => {
            void loadData();
        }, 0);

        return () => {
            window.clearTimeout(timeoutId);
        };
    }, []);

    /**
     * Sucht anhand des eingegebenen Benutzernamens nach anderen Benutzern.
     * @param event Das Submit-Event des Suchformulars.
     */
    async function handleSearch(
        event: FormEvent<HTMLFormElement>
    ) {
        event.preventDefault();

        setError("");
        setSuccess("");

        if (!search.trim()) {
            setSearchResults([]);
            return;
        }

        try {
            const results = await searchUsers(search.trim());
            setSearchResults(results);

        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Suche fehlgeschlagen."
            );
        }
    }

    /**
     * Sendet eine Freundschaftsanfrage an einen Benutzer.
     * @param userId ID des Benutzers, an den die Anfrage gesendet wird.
     */
    async function handleSendRequest(userId: number) {
        setError("");
        setSuccess("");

        try {
            await sendFriendRequest(userId);

            setSuccess("Freundschaftsanfrage wurde versendet.");

            setSearchResults(previous =>
                previous.filter(user => user.id !== userId)
            );

            await loadData();

        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Anfrage konnte nicht versendet werden."
            );
        }
    }

    /**
     * Nimmt eine eingehende Freundschaftsanfrage an.
     * @param id ID der Freundschaftsanfrage.
     */
    async function handleAcceptFriend(id: number) {
        setError("");
        setSuccess("");

        try {
            await acceptFriendRequest(id);

            setSuccess("Freundschaftsanfrage angenommen.");

            await loadData();

        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Anfrage konnte nicht angenommen werden."
            );
        }
    }

    /**
     * Lehnt eine eingehende Freundschaftsanfrage ab.
     * @param id ID der Freundschaftsanfrage.
     */
    async function handleRejectFriend(id: number) {
        setError("");
        setSuccess("");

        try {
            await rejectFriendRequest(id);

            setSuccess("Freundschaftsanfrage abgelehnt.");

            await loadData();

        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Anfrage konnte nicht abgelehnt werden."
            );
        }
    }

    /**
     * Entfernt einen bestehenden Freund nach vorheriger Bestätigung.
     * @param friend Der zu entfernende Freund.
     */
    async function handleRemoveFriend(friend: Friend) {
        const friendship = friendships.find(
            relationship =>
                relationship.requester.id === friend.id ||
                relationship.receiver.id === friend.id
        );

        if (!friendship) {
            setError("Freundschaft konnte nicht gefunden werden.");
            return;
        }

        if (!window.confirm(
            `Möchtest du ${friend.username} wirklich entfernen?`
        )) {
            return;
        }

        setError("");
        setSuccess("");

        try {
            await removeFriend(friendship.id);

            setSuccess(`${friend.username} wurde entfernt.`);

            await loadData();

        } catch (err) {
            setError(
                err instanceof Error
                    ? err.message
                    : "Freund konnte nicht entfernt werden."
            );
        }
    }

    return (
        <main className="friends-page">
            <div className="page-header">
                <h1>Meine Freunde</h1>
                <p>
                    Vernetze dich mit anderen Benutzern
                    und entdecke gemeinsam Mode.
                </p>
            </div>

            {error && (
                <p className="friends-message error-message" role="alert">
                    {error}
                </p>
            )}

            {success && (
                <p className="friends-message success-message" role="status">
                    {success}
                </p>
            )}

            <nav className="friends-tabs">
                <button
                    type="button"
                    className={activeTab === "friends" ? "active" : ""}
                    onClick={() => setActiveTab("friends")}
                >
                    Meine Freunde ({friends.length})
                </button>

                <button
                    type="button"
                    className={activeTab === "search" ? "active" : ""}
                    onClick={() => setActiveTab("search")}
                >
                    Freunde finden
                </button>

                <button
                    type="button"
                    className={activeTab === "requests" ? "active" : ""}
                    onClick={() => setActiveTab("requests")}
                >
                    Anfragen ({receivedRequests.length})
                </button>
            </nav>

            {loading && (
                <p>Daten werden geladen...</p>
            )}

            {/* MEINE FREUNDE */}
            {activeTab === "friends" && (
                <section className="friends-section">
                    <h2>Meine Freunde</h2>

                    {friends.length === 0 && (
                        <p>
                            Du hast noch keine Freunde hinzugefügt.
                        </p>
                    )}

                    <div className="friends-grid">
                        {friends.map(friend => (
                            <article
                                className="friend-card"
                                key={friend.id}
                            >
                                <h3>{friend.username}</h3>

                                <p>
                                    Ihr seid miteinander befreundet.
                                </p>

                                <button
                                    type="button"
                                    className="delete-button"
                                    onClick={() => handleRemoveFriend(friend)}
                                >
                                    Freund entfernen
                                </button>
                            </article>
                        ))}
                    </div>
                </section>
            )}

            {/* FREUNDE SUCHEN */}
            {activeTab === "search" && (
                <section className="friends-section">
                    <h2>Neue Freunde finden</h2>

                    <p>
                        Suche nach dem Benutzernamen der Person,
                        die du hinzufügen möchtest.
                    </p>

                    <form
                        className="friend-search"
                        onSubmit={handleSearch}
                    >
                        <input
                            type="text"
                            placeholder="Benutzernamen eingeben..."
                            value={search}
                            onChange={event => setSearch(event.target.value)}
                        />

                        <button type="submit">
                            Suchen
                        </button>
                    </form>

                    <div className="friends-grid">
                        {searchResults.map(user => (
                            <article
                                className="friend-card"
                                key={user.id}
                            >
                                <h3>{user.username}</h3>

                                <button
                                    type="button"
                                    onClick={() => handleSendRequest(user.id)}
                                >
                                    Freundschaftsanfrage senden
                                </button>
                            </article>
                        ))}
                    </div>

                    {searchResults.length === 0 && search.trim() && (
                        <p>
                            Keine Suchergebnisse gefunden.
                        </p>
                    )}
                </section>
            )}

            {/* FREUNDSCHAFTSANFRAGEN */}
            {activeTab === "requests" && (
                <section className="friends-section">
                    <h2>Eingehende Anfragen</h2>

                    {receivedRequests.length === 0 && (
                        <p>
                            Du hast keine offenen Freundschaftsanfragen.
                        </p>
                    )}

                    <div className="friends-grid">
                        {receivedRequests.map(request => (
                            <article
                                className="friend-card"
                                key={request.id}
                            >
                                <h3>{request.requester.username}</h3>

                                <p>
                                    Möchte sich mit dir verbinden.
                                </p>

                                <div className="friend-actions">
                                    <button
                                        type="button"
                                        onClick={() =>
                                            handleAcceptFriend(request.id)
                                        }
                                    >
                                        Annehmen
                                    </button>

                                    <button
                                        type="button"
                                        className="delete-button"
                                        onClick={() =>
                                            handleRejectFriend(request.id)
                                        }
                                    >
                                        Ablehnen
                                    </button>
                                </div>
                            </article>
                        ))}
                    </div>

                    <h2>Gesendete Anfragen</h2>

                    {sentRequests.length === 0 && (
                        <p>
                            Du hast keine offenen Anfragen versendet.
                        </p>
                    )}

                    <div className="friends-grid">
                        {sentRequests.map(request => (
                            <article
                                className="friend-card"
                                key={request.id}
                            >
                                <h3>{request.receiver.username}</h3>

                                <p>
                                    Deine Anfrage wartet auf eine Antwort.
                                </p>
                            </article>
                        ))}
                    </div>
                </section>
            )}
        </main>
    );
}