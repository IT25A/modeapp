package com.example.backend.item;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * Repository für den Zugriff auf Items in der Datenbank.
 * Enthält Methoden zum Abrufen und Filtern von Items.
 */
public interface ItemRepository
        extends JpaRepository<Item, Long> {

    /** Gibt alle Items eines bestimmten Users zurück. */
    List<Item> findByOwnerId(Long ownerId);

    /** Gibt alle Items einer bestimmten Kategorie zurück. */
    List<Item> findByCategory(Category category);

    /** Gibt alle aktuell verfügbaren Items zurück. */
    List<Item> findByBorrowedFalse();

    /**
     * Sucht Items eines Users anhand optionaler Filterkriterien.
     * Nicht angegebene Filter werden bei der Suche ignoriert.
     *
     * @param ownerId ID des Besitzers
     * @param category Kategorie des Items
     * @param color Farbe des Items
     * @param season Jahreszeit
     * @param occasion Anlass
     * @param borrowed Ausleihstatus
     * @param sort Sortierung der Ergebnisse
     * @return Gefilterte Liste der Items
     */
    @Query("""
       SELECT i FROM Item i
       WHERE i.owner.id = :ownerId
       AND (:category IS NULL OR i.category = :category)
       AND (:color IS NULL OR LOWER(i.color) = LOWER(CAST(:color AS string)))
       AND (:season IS NULL OR i.season = :season)
       AND (:occasion IS NULL OR i.occasion = :occasion)
       AND (:borrowed IS NULL OR i.borrowed = :borrowed)
   """)
    List<Item> findFilteredItems(
            @Param("ownerId") Long ownerId,
            @Param("category") Category category,
            @Param("color") String color,
            @Param("season") Season season,
            @Param("occasion") Occasion occasion,
            @Param("borrowed") Boolean borrowed,
            Sort sort
    );

}