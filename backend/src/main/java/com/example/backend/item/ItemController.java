package com.example.backend.item;

import com.example.backend.item.dto.ItemRequest;
import com.example.backend.item.dto.ItemResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Stellt REST-Endpunkte zur Verwaltung eigener Items und zum Abrufen von Items von Freunden bereit.
 * Die eigentliche Verarbeitung übernimmt der ItemService.
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // Alle eigenen Items anzeigen
    /**
     * Gibt alle Items des angemeldeten Benutzers zurück.
     *
     * @param authentication Authentifizierungsinformationen des Benutzers
     * @return Liste der eigenen Items
     */
    @GetMapping("/mine")
    public List<ItemResponse> getMyItems(
            Authentication authentication) {

        return itemService.getItemsByUser(authentication.getName());
    }

    // Eigene Items filtern und sortieren
    /**
     * Gibt die eigenen Items anhand optionaler Filter- und Sortierkriterien zurück.
     *
     * @param authentication Authentifizierungsinformationen des Benutzers
     * @param category gewünschte Kategorie
     * @param color gewünschte Farbe
     * @param season gewünschte Jahreszeit
     * @param occasion gewünschter Anlass
     * @param borrowed Filter für den Ausleihstatus
     * @param sortBy Feld für die Sortierung
     * @param sortDirection Sortierrichtung
     * @return Gefilterte und sortierte Liste der eigenen Items
     */
    @GetMapping("/mine/filter")
    public List<ItemResponse> getFilteredItems(
            Authentication authentication,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) Season season,
            @RequestParam(required = false) Occasion occasion,
            @RequestParam(required = false) Boolean borrowed,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDirection) {

        return itemService.getFilteredItemsByUser(
                authentication.getName(),
                category,
                color,
                season,
                occasion,
                borrowed,
                sortBy,
                sortDirection
        );
    }



    // Neues Item erstellen
    /**
     * Erstellt ein neues Item für den angemeldeten Benutzer.
     *
     * @param request Angaben zum neuen Item
     * @param image optionales Bild des Items
     * @param authentication Authentifizierungsinformationen des Benutzers
     * @return Das erstellte Item
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse createItem(

            @Valid @ModelAttribute ItemRequest request,

            @RequestParam(
                value = "image",
                required = false
            ) MultipartFile image,

            Authentication authentication) {

        return itemService.createItem(
                request,
                authentication.getName(),
                image
        );
    }

    // Eigenes Item aktualisieren
    /**
     * Aktualisiert ein eigenes Item und verarbeitet optional dessen Bild.
     *
     * @param id ID des zu aktualisierenden Items
     * @param request neue Angaben zum Item
     * @param image optionales neues Bild
     * @param removeImage gibt an, ob das bisherige Bild entfernt werden soll
     * @param authentication Authentifizierungsinformationen des Benutzers
     * @return Das aktualisierte Item
     */
    @PutMapping(
        value = "/{id}",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ItemResponse updateItem(

            @PathVariable Long id,

            @Valid @ModelAttribute ItemRequest request,

            @RequestParam(
                value = "image",
                required = false
            ) MultipartFile image,

            @RequestParam(
                value = "removeImage",
                required = false,
                defaultValue = "false"
            ) boolean removeImage,

            Authentication authentication) {

        return itemService.updateItem(
                id,
                request,
                authentication.getName(),
                image,
                removeImage
        );
    }

    // Eigenes Item löschen
    /**
     * Löscht ein eigenes Item des angemeldeten Benutzers.
     *
     * @param id ID des zu löschenden Items
     * @param authentication Authentifizierungsinformationen des Benutzers
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(
            @PathVariable Long id,
            Authentication authentication) {

        itemService.deleteItem(
                id, authentication.getName());
    }

    /**
     * Gibt die Items eines Freundes zurück.
     *
     * @param friendId ID des Freundes
     * @param authentication Authentifizierungsinformationen des Benutzers
     * @return Liste der Items des Freundes
     */
    @GetMapping("/friends/{friendId}")
    public List<ItemResponse> getFriendItems(
            @PathVariable Long friendId,
            Authentication authentication) {

        return itemService.getFriendItems(
            authentication.getName(),
            friendId
        );
    }

    // Bild eines eigenen Items abrufen
    /**
     * Gibt das Bild eines eigenen Items inklusive passender HTTP-Header zurück.
     *
     * @param id ID des Items
     * @param authentication Authentifizierungsinformationen des Benutzers
     * @return Bilddaten als HTTP-Antwort
     */
    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getItemImage(

            @PathVariable Long id,

            Authentication authentication) {

        Item item = itemService.getItemImage(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok()
                .contentType(
                    MediaType.parseMediaType(
                        item.getImageContentType()
                    )
                )
                .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=\"item-" + id + "\""
                )
                .header(
                    "X-Content-Type-Options",
                    "nosniff"
                )
                .body(item.getImage());
    }

}