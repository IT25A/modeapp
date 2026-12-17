package com.example.backend.item;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface ItemRepository
        extends JpaRepository<Item, Long> {

    // Alle Items eines bestimmten Users
    List<Item> findByOwnerId(Long ownerId);

    // Alle Items einer Kategorie
    List<Item> findByCategory(Category category);

    // Alle verfügbaren Items
    List<Item> findByBorrowedFalse();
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
