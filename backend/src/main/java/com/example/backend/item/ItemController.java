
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

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // Alle eigenen Items anzeigen
    @GetMapping("/mine")
    public List<ItemResponse> getMyItems(
            Authentication authentication) {

        return itemService.getItemsByUser(authentication.getName());
    }

    // Eigene Items filtern und sortieren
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

    // Einzelnes eigenes Item abrufen
    @GetMapping("/{id}")
    public ItemResponse getItemById(
            @PathVariable Long id,
            Authentication authentication) {

        return itemService.getItemById(
                id, authentication.getName());
    }

    // Neues Item erstellen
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
                image
        );
    }

    // Eigenes Item löschen
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(
            @PathVariable Long id,
            Authentication authentication) {

        itemService.deleteItem(
                id, authentication.getName());
    }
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
    // Bild eines eigenen Items löschen
    @DeleteMapping("/{id}/image")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItemImage(

            @PathVariable Long id,

            Authentication authentication) {

        itemService.deleteItemImage(
                id,
                authentication.getName()
        );
    }
}
