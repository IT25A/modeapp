package com.example.backend.friend;

import com.example.backend.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity für Freundschaftsanfragen und bestehende Freundschaften.
 * Verknüpft zwei Benutzer und speichert den Status sowie die Zeitpunkte.
 */
@Entity
@Table(name = "friendships")
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FriendshipStatus status = FriendshipStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime respondedAt;

    /** Gibt die ID der Freundschaft zurück. */
    public Long getId() {
        return id;
    }

    /** Gibt den Benutzer zurück, der die Anfrage gesendet hat. */
    public User getRequester() {
        return requester;
    }

    /** Setzt den Absender der Freundschaftsanfrage. */
    public void setRequester(User requester) {
        this.requester = requester;
    }

    /** Gibt den Empfänger der Freundschaftsanfrage zurück. */
    public User getReceiver() {
        return receiver;
    }

    /** Setzt den Empfänger der Freundschaftsanfrage. */
    public void setReceiver(User receiver) {
        this.receiver = receiver;
    }

    /** Gibt den aktuellen Status der Freundschaft zurück. */
    public FriendshipStatus getStatus() {
        return status;
    }

    /** Setzt den Status der Freundschaft. */
    public void setStatus(FriendshipStatus status) {
        this.status = status;
    }

    /** Gibt den Erstellungszeitpunkt der Freundschaftsanfrage zurück. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Gibt den Zeitpunkt der Antwort auf die Anfrage zurück. */
    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    /** Setzt den Zeitpunkt der Antwort auf die Anfrage. */
    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }
}