package com.example.backend.item.dto;

import com.example.backend.item.Category;
import com.example.backend.item.SubCategory;
import com.example.backend.item.Season;
import com.example.backend.item.Occasion;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO für das Erstellen und Übermitteln eines Kleidungsstücks.
 * Enthält die wichtigsten Angaben sowie Validierungsregeln für die Eingabedaten.
 */
public record ItemRequest(

    @NotBlank(message = "Name darf nicht leer sein")
    String name,

    String color,

    @DecimalMin(
        value = "0.0",
        message = "Preis darf nicht negativ sein"
    )
    BigDecimal price,

    @Size(
        max = 1000,
        message = "Beschreibung darf maximal 1000 Zeichen haben"
    )
    String description,

    Category category,

    SubCategory subCategory,

    Season season,

    Occasion occasion

) {}