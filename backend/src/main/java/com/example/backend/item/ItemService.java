package com.example.backend.item;


import com.example.backend.item.dto.*;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Set;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
     private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("name", "category", "color", "price");
    public ItemService(
            ItemRepository itemRepository,
            UserRepository userRepository) {

        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

     // create
    @Transactional
    public ItemResponse createItem(ItemRequest request, Long ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        Item item = new Item();

        item.setName(request.name());
        item.setColor(request.color());
        item.setPrice(request.price());
        item.setDescription(request.description());
        item.setCategory(request.category());
        item.setSubCategory(request.subCategory());
        item.setSeason(request.season());
        item.setOccasion(request.occasion());

        item.setOwner(owner);
        item.setBorrowed(false);

        Item savedItem = itemRepository.save(item);

        return mapToResponse(savedItem);
    }
    //update
    @Transactional
    public ItemResponse updateItem(
            Long id,
            ItemRequest request) {

        Item item = itemRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Item not found"));

        item.setName(request.name());
        item.setColor(request.color());
        item.setPrice(request.price());
        item.setDescription(request.description());
        item.setCategory(request.category());
        item.setSubCategory(request.subCategory());
        item.setSeason(request.season());
        item.setOccasion(request.occasion());

        Item updatedItem = itemRepository.save(item);

        return mapToResponse(updatedItem);
    }

 
    //delete
    @Transactional
    public void deleteItem(Long id) {

        Item item = itemRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Item not found"));

        itemRepository.delete(item);
    }
    //read
    // Alle Items eines Users anzeigen
    @Transactional(readOnly = true)
    public List<ItemResponse> getItemsByUser(Long userId) {

        return itemRepository.findByOwnerId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Einzelnes Item anzeigen
    @Transactional(readOnly = true)
    public ItemResponse getItemById(Long id) {

        Item item = itemRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Item not found"));

        return mapToResponse(item);
    }
     // Alle Items eines Users mit Filtern und Sortierung
    @Transactional(readOnly = true)
    public List<ItemResponse> getFilteredItemsByUser(
            Long userId,
            Category category,
            String color,
            Season season,
            Occasion occasion,
            Boolean borrowed,
            String sortBy,
            String sortDirection) {

        // Erlaubte Sortierfelder überprüfen
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ungültiges Sortierfeld"
            );
        }

        // Sortierrichtung überprüfen
        Sort.Direction direction;

        try {
            direction = Sort.Direction.fromString(sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ungültige Sortierrichtung"
            );
        }

        Sort sort = Sort.by(direction, sortBy);

        return itemRepository.findFilteredItems(
                        userId,
                        category,
                        color,
                        season,
                        occasion,
                        borrowed,
                        sort
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Entity in Response DTO umwandeln
    private ItemResponse mapToResponse(Item item) {

        return new ItemResponse(
            item.getId(),
            item.getName(),
            item.getColor(),
            item.getPrice(),
            item.getDescription(),
            item.getCategory(),
            item.getSubCategory(),
            item.getSeason(),
            item.getOccasion(),
            item.isBorrowed(),
            item.getBorrowedUntil(),
            item.getOwner().getId()
        );
    }

}
