
package com.example.backend.item;

import com.example.backend.item.dto.ItemRequest;
import com.example.backend.item.dto.ItemResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse createItem(
            @Valid @RequestBody ItemRequest request,
            Authentication authentication) {

        return itemService.createItem(
                request, authentication.getName());
    }

    // Eigenes Item aktualisieren
    @PutMapping("/{id}")
    public ItemResponse updateItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request,
            Authentication authentication) {

        return itemService.updateItem(
                id, request, authentication.getName());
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
}
