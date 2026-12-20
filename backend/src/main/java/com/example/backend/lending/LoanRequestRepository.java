package com.example.backend.lending;

import com.example.backend.item.Item;
import com.example.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

import java.util.List;

/**
 * Repository für den Zugriff auf Ausleihanfragen in der Datenbank.
 * Enthält Abfragen für Anfragen von und an bestimmte User.
 */
public interface LoanRequestRepository
        extends JpaRepository<LoanRequest, Long> {

    /** Gibt alle Anfragen eines Users absteigend nach Erstellungsdatum zurück. */
    List<LoanRequest> findByRequesterOrderByCreatedAtDesc(
        User requester
    );

    /** Gibt alle eingegangenen Anfragen eines Users absteigend nach Erstellungsdatum zurück. */
    List<LoanRequest> findByOwnerOrderByCreatedAtDesc(
        User owner
    );

    /** Gibt alle Anfragen eines Besitzers mit einem bestimmten Status zurück. */
    List<LoanRequest> findByOwnerAndStatusOrderByCreatedAtDesc(
        User owner,
        LoanStatus status
    );

    /** Prüft, ob für ein Item eine Anfrage mit einem bestimmten Status existiert. */
    List<LoanRequest> findByItemAndStatus(
        Item item,
        LoanStatus status
    );

    /** Prüft, ob für ein Item eine Anfrage mit einem bestimmten Status existiert. */
    boolean existsByItemAndStatus(
        Item item,
        LoanStatus status
    );

    /** Sucht eine Anfrage anhand ihrer ID und des Besitzers. */
    Optional<LoanRequest> findByIdAndOwner(
        Long id,
        User owner
    );

    /** Sucht eine Anfrage anhand ihrer ID und des anfragenden Users. */
    Optional<LoanRequest> findByIdAndRequester(
        Long id,
        User requester
    );
}