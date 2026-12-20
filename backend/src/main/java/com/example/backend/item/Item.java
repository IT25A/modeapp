package com.example.backend.item;

import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.GenerationType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Column;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.example.backend.user.User;

/**
 * Entity für Kleidungsstücke und Accessoires.
 * Speichert Artikeldaten, Ausleihinformationen, Bilder und den zugehörigen Besitzer.
 */
@Entity
@Table (name = "items")
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String color;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    private Occasion occasion;

    @Enumerated(EnumType.STRING)
    private Season season;

    @Enumerated(EnumType.STRING)
    private Category category;

    @Enumerated(EnumType.STRING)
    private SubCategory subCategory;

    private boolean borrowed = false;

    private LocalDate borrowedUntil;

    // Optional gespeichertes Item-Bild
    @Column(name = "image", columnDefinition = "bytea")
    private byte[] image;

    @Column(name = "image_content_type", length = 100)
    private String imageContentType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    // Getter und Setter

    /** Gibt die eindeutige ID des Artikels zurück. */
    public Long getId() {
        return id;
    }

    /** Gibt den Namen des Artikels zurück. */
    public String getName() {
        return name;
    }

    /** Setzt den Namen des Artikels. */
    public void setName(String name) {
        this.name = name;
    }

    /** Gibt die Farbe des Artikels zurück. */
    public String getColor() {
        return color;
    }

    /** Setzt die Farbe des Artikels. */
    public void setColor(String color) {
        this.color = color;
    }

    /** Gibt den Preis des Artikels zurück. */
    public BigDecimal getPrice() {
        return price;
    }

    /** Setzt den Preis des Artikels. */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /** Gibt die Beschreibung des Artikels zurück. */
    public String getDescription() {
        return description;
    }

    /** Setzt die Beschreibung des Artikels. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Gibt die Hauptkategorie des Artikels zurück. */
    public Category getCategory() {
        return category;
    }

    /** Setzt die Hauptkategorie des Artikels. */
    public void setCategory(Category category) {
        this.category = category;
    }

    /** Gibt die Unterkategorie des Artikels zurück. */
    public SubCategory getSubCategory() {
        return subCategory;
    }

    /** Setzt die Unterkategorie des Artikels. */
    public void setSubCategory(SubCategory subCategory) {
        this.subCategory = subCategory;
    }

    /** Gibt die Jahreszeit des Artikels zurück. */
    public Season getSeason() {
        return season;
    }

    /** Setzt die Jahreszeit des Artikels. */
    public void setSeason(Season season) {
        this.season = season;
    }

    /** Gibt den Anlass zurück, für den der Artikel geeignet ist. */
    public Occasion getOccasion() {
        return occasion;
    }

    /** Setzt den Anlass, für den der Artikel geeignet ist. */
    public void setOccasion(Occasion occasion) {
        this.occasion = occasion;
    }

    /** Gibt an, ob der Artikel aktuell ausgeliehen ist. */
    public boolean isBorrowed() {
        return borrowed;
    }

    /** Setzt den Ausleihstatus des Artikels. */
    public void setBorrowed(boolean borrowed) {
        this.borrowed = borrowed;
    }

    /** Gibt das Datum zurück, bis zu dem der Artikel ausgeliehen ist. */
    public LocalDate getBorrowedUntil() {
        return borrowedUntil;
    }

    /** Setzt das Rückgabedatum des ausgeliehenen Artikels. */
    public void setBorrowedUntil(LocalDate borrowedUntil) {
        this.borrowedUntil = borrowedUntil;
    }

    /** Gibt den Besitzer des Artikels zurück. */
    public User getOwner() {
        return owner;
    }

    /** Setzt den Besitzer des Artikels. */
    public void setOwner(User owner) {
        this.owner = owner;
    }

    /** Gibt die gespeicherten Bilddaten zurück. */
    public byte[] getImage() {
        return image;
    }

    /** Speichert die Bilddaten des Artikels. */
    public void setImage(byte[] image) {
        this.image = image;
    }

    /** Gibt den MIME-Type des gespeicherten Bildes zurück. */
    public String getImageContentType() {
        return imageContentType;
    }

    /** Setzt den MIME-Type des gespeicherten Bildes. */
    public void setImageContentType(String imageContentType) {
        this.imageContentType = imageContentType;
    }
}