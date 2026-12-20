package com.example.backend.lending;

import com.example.backend.item.Item;
import com.example.backend.user.User;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity für Ausleihanfragen zwischen Usern.
 * Verknüpft das Item mit dem anfragenden User und dessen Besitzer.
 */
@Entity
@Table(name = "loan_requests")
public class LoanRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanStatus status = LoanStatus.PENDING;

    @Column(nullable = false)
    private LocalDate requestedUntil;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime acceptedAt;

    private LocalDateTime returnedAt;

    /** Gibt die ID der Ausleihanfrage zurück. */
    public Long getId() {
        return id;
    }

    /** Gibt das zugehörige Item zurück. */
    public Item getItem() {
        return item;
    }

    /** Setzt das auszuleihende Item. */
    public void setItem(Item item) {
        this.item = item;
    }

    /** Gibt den anfragenden User zurück. */
    public User getRequester() {
        return requester;
    }

    /** Setzt den anfragenden User. */
    public void setRequester(User requester) {
        this.requester = requester;
    }

    /** Gibt den Besitzer des Items zurück. */
    public User getOwner() {
        return owner;
    }

    /** Setzt den Besitzer des Items. */
    public void setOwner(User owner) {
        this.owner = owner;
    }

    /** Gibt den aktuellen Status der Ausleihanfrage zurück. */
    public LoanStatus getStatus() {
        return status;
    }

    /** Setzt den Status der Ausleihanfrage. */
    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    /** Gibt das gewünschte Rückgabedatum zurück. */
    public LocalDate getRequestedUntil() {
        return requestedUntil;
    }

    /** Setzt das gewünschte Rückgabedatum. */
    public void setRequestedUntil(LocalDate requestedUntil) {
        this.requestedUntil = requestedUntil;
    }

    /** Gibt den Erstellungszeitpunkt der Anfrage zurück. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Gibt den Zeitpunkt der Annahme zurück. */
    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    /** Setzt den Zeitpunkt der Annahme. */
    public void setAcceptedAt(LocalDateTime acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    /** Gibt den Zeitpunkt der Rückgabe zurück. */
    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    /** Setzt den Zeitpunkt der Rückgabe. */
    public void setReturnedAt(LocalDateTime returnedAt) {
        this.returnedAt = returnedAt;
    }
}