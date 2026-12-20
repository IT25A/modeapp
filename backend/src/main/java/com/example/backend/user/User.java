package com.example.backend.user;

import jakarta.persistence.*;

/**
 * Entity für Benutzer und deren Anmeldedaten.
 * Wird über JPA in der Tabelle "users" gespeichert.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    // Getter und Setter

    /**
     * Gibt die ID des Benutzers zurück.
     *
     * @return Benutzer-ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Gibt den Benutzernamen zurück.
     *
     * @return Benutzername
     */
    public String getUsername() {
        return username;
    }

    /**
     * Setzt den Benutzernamen.
     *
     * @param username Neuer Benutzername
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gibt die E-Mail-Adresse zurück.
     *
     * @return E-Mail-Adresse
     */
    public String getEmail() {
        return email;
    }

    /**
     * Setzt die E-Mail-Adresse.
     *
     * @param email Neue E-Mail-Adresse
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gibt das gespeicherte Passwort zurück.
     *
     * @return Verschlüsseltes Passwort
     */
    public String getPassword() {
        return password;
    }

    /**
     * Setzt das Passwort.
     *
     * @param password Verschlüsseltes Passwort
     */
    public void setPassword(String password) {
        this.password = password;
    }
}