
import { useEffect, useState } from "react";

import type { Friend } from "../api/friends";
import { getFriends } from "../api/friends";

import ItemCard from "../components/ItemCard";
import ItemSort from "../components/ItemSort";
import ItemFilter from "../components/ItemFilter";

import type {
    SortCriterion,
    SortDirection,
    ItemFilters
} from "../types/SortAndFilter";

import {
    getReceivedLoans,
    getSentLoans,
    createLoanRequest,
    acceptLoan,
    rejectLoan,
    returnLoan,
    cancelLoan,
    type LoanRequest
} from "../api/loans";

import { getFriendItems } from "../api/items";
import type { Item } from "../types/Item";

type LendingTab = "borrow" | "received" | "sent";

export default function LendingPage() {

    const [activeTab, setActiveTab] =
        useState<LendingTab>("borrow");

    const [friends, setFriends] =
        useState<Friend[]>([]);

    const [selectedFriend, setSelectedFriend] =
        useState<Friend | null>(null);

    const [friendItems, setFriendItems] =
        useState<Item[]>([]);
    // Sortierung des fremden Kleiderschranks
    const [friendSortCriterion, setFriendSortCriterion] =
        useState<SortCriterion | "">("");

    const [friendSortDirection, setFriendSortDirection] =
        useState<SortDirection>("asc");

    // Filter des fremden Kleiderschranks
    const [friendFilters, setFriendFilters] =
        useState<ItemFilters>({
            category: "all",
            color: "all",
            season: "all",
            occasion: "all",
            borrowed: "all"
        });

    // Filter ein- und ausblenden
    const [showFriendFilters, setShowFriendFilters] =
        useState(false);

    const [receivedLoans, setReceivedLoans] =
        useState<LoanRequest[]>([]);

    const [sentLoans, setSentLoans] =
        useState<LoanRequest[]>([]);

    const [returnDates, setReturnDates] =
        useState<Record<number, string>>({});

    const [loading, setLoading] = useState(false);

    const [loadingItems, setLoadingItems] = useState(false);

    const [error, setError] = useState("");

    const [success, setSuccess] = useState("");
    

    // Aktuelles Datum im Format YYYY-MM-DD
    const now = new Date();

    const today =
        `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
    
    // Datum deutsch anzeigen
    function formatDate(date: string) {

        if (!date) return "-";

        const [year, month, day] = date.split("-");

        return `${day}.${month}.${year}`;
    }

    // Status übersetzen
    function getStatusLabel(status: string) {

        const labels: Record<string, string> = {
            PENDING: "Ausstehend",
            ACTIVE: "Aktiv ausgeliehen",
            REJECTED: "Abgelehnt",
            RETURNED: "Zurückgegeben",
            CANCELLED: "Storniert"
        };

        return labels[status] || status;
    }

    // Freunde und Ausleihen laden
    async function loadData() {

        setLoading(true);
        setError("");

        try {

            const [
                loadedFriends,
                loadedReceivedLoans,
                loadedSentLoans
            ] = await Promise.all([

                getFriends(),
                getReceivedLoans(),
                getSentLoans()

            ]);

            setFriends(loadedFriends);
            setReceivedLoans(loadedReceivedLoans);
            setSentLoans(loadedSentLoans);

        } catch (err) {

            setError(
                err instanceof Error
                    ? err.message
                    : "Daten konnten nicht geladen werden."
            );

        } finally {

            setLoading(false);

        }
    }

    useEffect(() => {
        void loadData();
    }, []);

    // Kleiderschrank eines Freundes öffnen
    async function handleSelectFriend(friend: Friend) {

        setSelectedFriend(friend);
        setFriendItems([]);

        // Sortierung zurücksetzen
        setFriendSortCriterion("");
        setFriendSortDirection("asc");

        // Filter zurücksetzen
        setFriendFilters({
            category: "all",
            color: "all",
            season: "all",
            occasion: "all",
            borrowed: "all"
        });

        setShowFriendFilters(false);

        setError("");
        setSuccess("");
        setLoadingItems(true);

        try {

            const items = await getFriendItems(friend.id);

            setFriendItems(items);

        } catch (err) {

            setError(
                err instanceof Error
                    ? err.message
                    : "Kleiderschrank konnte nicht geladen werden."
            );

        } finally {

            setLoadingItems(false);

        }
    }
    // Kleidungsstücke des Freundes filtern und sortieren
const visibleFriendItems = friendItems
    .filter(item => {

        if (
            friendFilters.category !== "all" &&
            item.category !== friendFilters.category
        ) {
            return false;
        }

        if (
            friendFilters.color !== "all" &&
            item.color !== friendFilters.color
        ) {
            return false;
        }

        if (
            friendFilters.season !== "all" &&
            item.season !== friendFilters.season
        ) {
            return false;
        }

        if (
            friendFilters.occasion !== "all" &&
            item.occasion !== friendFilters.occasion
        ) {
            return false;
        }

        if (
            friendFilters.borrowed === "yes" &&
            !item.borrowed
        ) {
            return false;
        }

        if (
            friendFilters.borrowed === "no" &&
            item.borrowed
        ) {
            return false;
        }

        return true;

    })
    .sort((a, b) => {

        if (!friendSortCriterion) {
            return 0;
        }

        const aValue = a[friendSortCriterion];
        const bValue = b[friendSortCriterion];

        let result = 0;

        if (
            typeof aValue === "number" &&
            typeof bValue === "number"
        ) {

            result = aValue - bValue;

        } else {

            result = String(aValue ?? "")
                .localeCompare(
                    String(bValue ?? ""),
                    "de"
                );

        }

        return friendSortDirection === "asc"
            ? result
            : -result;

    });
    // Ausleihe anfragen
    async function handleBorrow(item: Item) {

        const requestedUntil = returnDates[item.id];

        if (!requestedUntil) {

            setError("Bitte wähle ein Rückgabedatum.");
            setSuccess("");
            return;

        }

        if (requestedUntil < today) {

            setError("Das Rückgabedatum darf nicht in der Vergangenheit liegen.");
            setSuccess("");
            return;

        }

        setError("");
        setSuccess("");

        try {

            await createLoanRequest(
                item.id,
                requestedUntil
            );

            setSuccess(
                `Deine Anfrage für "${item.name}" wurde versendet.`
            );

            setReturnDates(previous => ({
                ...previous,
                [item.id]: ""
            }));

            await loadData();

        } catch (err) {

            setError(
                err instanceof Error
                    ? err.message
                    : "Ausleihe konnte nicht angefragt werden."
            );

        }
    }

    // Ausleihe annehmen
    async function handleAcceptLoan(id: number) {

        setError("");
        setSuccess("");

        try {

            await acceptLoan(id);

            setSuccess("Die Ausleihe wurde angenommen.");

            await loadData();

            if (selectedFriend) {
                await handleSelectFriend(selectedFriend);
            }

        } catch (err) {

            setError(
                err instanceof Error
                    ? err.message
                    : "Ausleihe konnte nicht angenommen werden."
            );

        }
    }

    // Ausleihe ablehnen
    async function handleRejectLoan(id: number) {

        setError("");
        setSuccess("");

        try {

            await rejectLoan(id);

            setSuccess("Die Ausleiheanfrage wurde abgelehnt.");

            await loadData();

        } catch (err) {

            setError(
                err instanceof Error
                    ? err.message
                    : "Ausleiheanfrage konnte nicht abgelehnt werden."
            );

        }
    }

    // Rückgabe bestätigen
    async function handleReturn(id: number) {

        setError("");
        setSuccess("");

        try {

            await returnLoan(id);

            setSuccess("Die Rückgabe wurde bestätigt.");

            await loadData();

            if (selectedFriend) {
                await handleSelectFriend(selectedFriend);
            }

        } catch (err) {

            setError(
                err instanceof Error
                    ? err.message
                    : "Rückgabe konnte nicht bestätigt werden."
            );

        }
    }

    // Eigene Anfrage stornieren
    async function handleCancelLoan(id: number) {

        setError("");
        setSuccess("");

        try {

            await cancelLoan(id);

            setSuccess("Deine Anfrage wurde storniert.");

            await loadData();

        } catch (err) {

            setError(
                err instanceof Error
                    ? err.message
                    : "Anfrage konnte nicht storniert werden."
            );

        }
    }

    // Karte einer Ausleihe anzeigen
    function renderLoanCard(
        loan: LoanRequest,
        received: boolean
    ) {

        return (

            <article className="lending-card" key={loan.id}>

                <div className="lending-card-content">

                    <h3>{loan.itemName}</h3>

                    <p>
                        {received
                            ? `Angefragt von: ${loan.requesterUsername}`
                            : `Eigentümer: ${loan.ownerUsername}`}
                    </p>

                    <p>
                        Rückgabe bis: {formatDate(loan.requestedUntil)}
                    </p>

                    <p>
                        Status: <strong>
                            {getStatusLabel(loan.status)}
                        </strong>
                    </p>

                </div>

                {received && loan.status === "PENDING" && (

                    <div className="lending-actions">

                        <button
                            type="button"
                            onClick={() => handleAcceptLoan(loan.id)}
                        >
                            Annehmen
                        </button>

                        <button
                            type="button"
                            className="delete-button"
                            onClick={() => handleRejectLoan(loan.id)}
                        >
                            Ablehnen
                        </button>

                    </div>

                )}

                {received && loan.status === "ACTIVE" && (

                    <button
                        type="button"
                        onClick={() => handleReturn(loan.id)}
                    >
                        Rückgabe bestätigen
                    </button>

                )}

                {!received && loan.status === "PENDING" && (

                    <button
                        type="button"
                        className="delete-button"
                        onClick={() => handleCancelLoan(loan.id)}
                    >
                        Anfrage stornieren
                    </button>

                )}

            </article>

        );
    }

    return (

        <main className="lending-page">

            <header className="lending-header">

                <h1>Ausleihen</h1>

                <p>
                    Entdecke die Kleidung deiner Freunde
                    und leihe dir deine Lieblingsstücke aus.
                </p>

            </header>

            {error && (

                <div className="lending-message error-message" role="alert">
                    {error}
                </div>

            )}

            {success && (

                <div className="lending-message success-message" role="status">
                    {success}
                </div>

            )}

            <nav className="lending-tabs">

                <button
                    type="button"
                    className={activeTab === "borrow" ? "active" : ""}
                    onClick={() => setActiveTab("borrow")}
                >
                    Kleidung ausleihen
                </button>

                <button
                    type="button"
                    className={activeTab === "received" ? "active" : ""}
                    onClick={() => setActiveTab("received")}
                >
                    Eingehende Anfragen
                    ({receivedLoans.filter(
                        loan => loan.status === "PENDING"
                    ).length})
                </button>

                <button
                    type="button"
                    className={activeTab === "sent" ? "active" : ""}
                    onClick={() => setActiveTab("sent")}
                >
                    Meine Ausleihen
                </button>

            </nav>

            {loading && (
                <p>Daten werden geladen...</p>
            )}

            {/* KLEIDUNG AUSLEIHEN */}

            {activeTab === "borrow" && (

                <section className="lending-section">

                    <h2>Bei Freunden stöbern</h2>

                    <p>
                        Wähle einen Freund aus, um seinen
                        Kleiderschrank anzusehen.
                    </p>

                    {friends.length === 0 && (

                        <p>
                            Du hast noch keine Freunde.
                            Füge zuerst Freunde hinzu.
                        </p>

                    )}

                    <div className="lending-friends">

                        {friends.map(friend => (

                            <button
                                type="button"
                                key={friend.id}
                                className={
                                    selectedFriend?.id === friend.id
                                        ? "lending-friend active"
                                        : "lending-friend"
                                }
                                onClick={() => handleSelectFriend(friend)}
                            >

                                {friend.username}

                                <span>
                                    Kleiderschrank ansehen →
                                </span>

                            </button>

                        ))}

                    </div>

                    
                    {selectedFriend && (

                        <section className="lending-wardrobe">

                            <h2>
                                Kleiderschrank von {selectedFriend.username}
                            </h2>

                            {loadingItems && (
                                <p>Kleidung wird geladen...</p>
                            )}

                            {!loadingItems && friendItems.length === 0 && (

                                <div className="empty-state">

                                    <h2>Dieser Kleiderschrank ist noch leer.</h2>

                                    <p>
                                        Dein Freund hat noch keine Kleidungsstücke hinzugefügt.
                                    </p>

                                </div>

                            )}

                            {!loadingItems && friendItems.length > 0 && (

                                <>

                                    <section className="organize-section">

                                        <div className="organize-header">

                                            <div>
                                                <h2>Kleidungsstücke organisieren</h2>

                                                <p>
                                                    Durchsuche den Kleiderschrank
                                                    und finde dein Lieblingsstück.
                                                </p>
                                            </div>

                                            <button
                                                type="button"
                                                onClick={() => {

                                                    setFriendSortCriterion("");
                                                    setFriendSortDirection("asc");

                                                    setFriendFilters({
                                                        category: "all",
                                                        color: "all",
                                                        season: "all",
                                                        occasion: "all",
                                                        borrowed: "all"
                                                    });

                                                }}
                                            >
                                                ↺ Zurücksetzen
                                            </button>

                                        </div>

                                        <ItemSort
                                            sortCriterion={friendSortCriterion}
                                            sortDirection={friendSortDirection}
                                            onCriterionChange={setFriendSortCriterion}
                                            onDirectionChange={setFriendSortDirection}
                                        />

                                        <button
                                            type="button"
                                            onClick={() =>
                                                setShowFriendFilters(current => !current)
                                            }
                                            aria-expanded={showFriendFilters}
                                        >
                                            ☷ Filtern {showFriendFilters ? "⌃" : "⌄"}
                                        </button>

                                        {showFriendFilters && (

                                            <ItemFilter
                                                items={friendItems}
                                                filters={friendFilters}
                                                onFilterChange={setFriendFilters}
                                            />

                                        )}

                                    </section>

                                    <p>
                                        {visibleFriendItems.length} Kleidungsstücke angezeigt
                                    </p>

                                    {visibleFriendItems.length === 0 ? (

                                        <div className="empty-state">

                                            <h2>Keine passenden Kleidungsstücke gefunden.</h2>

                                            <p>
                                                Ändere deine Filter, um weitere Kleidungsstücke
                                                zu finden.
                                            </p>

                                        </div>

                                    ) : (

                                        <section className="item-grid">

                                            {visibleFriendItems.map(item => (

                                                <ItemCard

                                                    key={item.id}

                                                    item={item}

                                                    readOnly={true}

                                                    footer={

                                                        item.borrowed ? (

                                                            <p className="lending-unavailable">
                                                                Dieses Kleidungsstück ist
                                                                bereits ausgeliehen.
                                                            </p>

                                                        ) : (

                                                            <div className="lending-borrow-form">

                                                                <label
                                                                    htmlFor={`return-${item.id}`}
                                                                >
                                                                    Gewünschtes Rückgabedatum
                                                                </label>

                                                                <input

                                                                    id={`return-${item.id}`}

                                                                    type="date"

                                                                    min={today}

                                                                    value={
                                                                        returnDates[item.id] || ""
                                                                    }

                                                                    onChange={event =>

                                                                        setReturnDates(previous => ({
                                                                            ...previous,
                                                                            [item.id]: event.target.value
                                                                        }))

                                                                    }

                                                                />

                                                                <button

                                                                    type="button"

                                                                    onClick={() =>
                                                                        handleBorrow(item)
                                                                    }

                                                                >
                                                                    Ausleihe anfragen

                                                                </button>

                                                            </div>

                                                        )

                                                    }

                                                />

                                            ))}

                                        </section>

                                    )}

                                </>

                            )}

                        </section>

                    )}

                </section>

            )}

            {/* EINGEHENDE ANFRAGEN */}

            {activeTab === "received" && (

                <section className="lending-section">

                    <h2>Eingehende Ausleihanfragen</h2>

                    <p>
                        Hier kannst du Anfragen zu deinen Kleidungsstücken
                        verwalten.
                    </p>

                    {receivedLoans.length === 0 && (

                        <p>
                            Du hast noch keine Ausleihanfragen erhalten.
                        </p>

                    )}

                    <div className="lending-grid">

                        {receivedLoans.map(loan =>
                            renderLoanCard(loan, true)
                        )}

                    </div>

                </section>

            )}

            {/* EIGENE AUSLEIHEN */}

            {activeTab === "sent" && (

                <section className="lending-section">

                    <h2>Meine Ausleihen</h2>

                    <p>
                        Hier findest du deine eigenen Ausleihanfragen
                        und den aktuellen Status deiner Ausleihen.
                    </p>

                    {sentLoans.length === 0 && (

                        <p>
                            Du hast bisher keine Kleidung ausgeliehen.
                        </p>

                    )}

                    <div className="lending-grid">

                        {sentLoans.map(loan =>
                            renderLoanCard(loan, false)
                        )}

                    </div>

                </section>

            )}

        </main>

    );
}
