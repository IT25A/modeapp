
package com.example.backend.item;

import com.example.backend.item.dto.ItemRequest;
import com.example.backend.item.dto.ItemResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }
    //update
    @PutMapping("/{id}")
    public ItemResponse updateItem(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request) {

        return itemService.updateItem(id, request);
    }
    //read
    // Alle Items eines Users
    @GetMapping("/user/{userId}")
    public List<ItemResponse> getItemsByUser(
            @PathVariable Long userId,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) String color,
            @RequestParam(required = false) Season season,
            @RequestParam(required = false) Occasion occasion,
            @RequestParam(required = false) Boolean borrowed,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {

        return itemService.getFilteredItemsByUser(
                userId,
                category,
                color,
                season,
                occasion,
                borrowed,
                sortBy,
                sortDirection
        );
    }

    // Einzelnes Item abrufen
    @GetMapping("/{id}")
    public ItemResponse getItemById(
            @PathVariable Long id) {

        return itemService.getItemById(id);
    }

    // create
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse createItem(
            @Valid @RequestBody ItemRequest request,
            @RequestParam Long ownerId) {

        return itemService.createItem(request, ownerId);
    }

    //delete
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(
            @PathVariable Long id) {

        itemService.deleteItem(id);
    }
}
