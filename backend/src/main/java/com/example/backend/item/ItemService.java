
package com.example.backend.item;

import com.example.backend.item.dto.*;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;
import com.example.backend.friend.FriendshipService;


import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final FriendshipService friendshipService;
    private final ImageService imageService;

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("name", "category", "color", "price");

    public ItemService(
            ItemRepository itemRepository,
            UserRepository userRepository,
            FriendshipService friendshipService,
            ImageService imageService) {

        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.friendshipService = friendshipService;
        this.imageService = imageService;
    }

    // Angemeldeten User anhand seiner E-Mail finden
    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    // Item finden und prüfen, ob es dem angemeldeten User gehört
    private Item findOwnedItem(Long id, String email) {

        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Item not found"));

        if (!item.getOwner().getEmail().equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Item not found");
        }

        return item;
    }

    // Entity in Response DTO umwandeln
    private ItemResponse mapToResponse(Item item) {

        boolean hasImage = item.getImage() != null
                && item.getImage().length > 0;

        String imageUrl = hasImage
                ? "/api/items/" + item.getId() + "/image"
                : null;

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
                item.getOwner().getId(),
                hasImage,
                imageUrl
        );
    }

    // CREATE

    // Kompatibilität für bisherige Tests und Aufrufe ohne Bild
    @Transactional
    public ItemResponse createItem(ItemRequest request, String email) {
        return createItem(request, email, null);
    }
    @Transactional
    public ItemResponse createItem(
            ItemRequest request,
            String email,
            org.springframework.web.multipart.MultipartFile image) {

        User owner = findUserByEmail(email);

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

        // Bild ist optional
        if (image != null && !image.isEmpty()) {
            imageService.setImage(item, image);
        }

        Item savedItem = itemRepository.save(item);

        return mapToResponse(savedItem);
    }

    // UPDATE
    // Kompatibilität für bisherige Tests und Aufrufe ohne neues Bild
    @Transactional
    public ItemResponse updateItem(
            Long id,
            ItemRequest request,
            String email) {

        return updateItem(id, request, email, null);
    }
    @Transactional
    public ItemResponse updateItem(
            Long id,
            ItemRequest request,
            String email,
            org.springframework.web.multipart.MultipartFile image) {

        return updateItem(
            id,
            request,
            email,
            image,
            false
        );
    }

    // Bild eines eigenen Items abrufen
    @Transactional(readOnly = true)
    public Item getItemImage(Long id, String email) {

        Item item = itemRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Item not found"
            ));

        boolean isOwner = item.getOwner().getEmail().equals(email);

        if (!isOwner) {

            User currentUser = findUserByEmail(email);

            if (!friendshipService.areFriends(
                    currentUser,
                    item.getOwner())) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Item not found"
                );
            }
        }

        if (item.getImage() == null ||
            item.getImage().length == 0) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Für dieses Item ist kein Bild gespeichert."
            );
        }

        return item;
    }

    // Bild eines eigenen Items löschen
    @Transactional
    public void deleteItemImage(Long id, String email) {

        Item item = findOwnedItem(id, email);

        if (item.getImage() == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Dieses Item besitzt kein Bild."
            );
        }

        imageService.removeImage(item);

        itemRepository.save(item);
    }


    // DELETE
    @Transactional
    public void deleteItem(Long id, String email) {

        Item item = findOwnedItem(id, email);

        itemRepository.delete(item);
    }

    // READ: Alle eigenen Items
    @Transactional(readOnly = true)
    public List<ItemResponse> getItemsByUser(String email) {

        User owner = findUserByEmail(email);

        return itemRepository.findByOwnerId(owner.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // READ: Einzelnes eigenes Item
    @Transactional(readOnly = true)
    public ItemResponse getItemById(Long id, String email) {

        Item item = findOwnedItem(id, email);

        return mapToResponse(item);
    }

    // FILTER UND SORTIERUNG: Nur eigene Items
    @Transactional(readOnly = true)
    public List<ItemResponse> getFilteredItemsByUser(
            String email,
            Category category,
            String color,
            Season season,
            Occasion occasion,
            Boolean borrowed,
            String sortBy,
            String sortDirection) {

        User owner = findUserByEmail(email);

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
                        owner.getId(),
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

    @Transactional(readOnly = true)
    public List<ItemResponse> getFriendItems(
            String currentEmail,
            Long friendId) {

        User currentUser = userRepository.findByEmail(currentEmail)
            .orElseThrow(() ->
                new RuntimeException("User not found")
            );

        User friend = userRepository.findById(friendId)
            .orElseThrow(() ->
                new RuntimeException("Friend not found")
            );

        if (!friendshipService.areFriends(currentUser, friend)) {
            throw new RuntimeException(
                "You are not allowed to view this wardrobe"
            );
        }

        return itemRepository.findByOwnerId(friendId)
            .stream()
            .map(this::mapToResponse)
            .toList();
    }
    @Transactional
    public ItemResponse updateItem(
            Long id,
            ItemRequest request,
            String email,
            org.springframework.web.multipart.MultipartFile image,
            boolean removeImage) {

        Item item = findOwnedItem(id, email);

        item.setName(request.name());
        item.setColor(request.color());
        item.setPrice(request.price());
        item.setDescription(request.description());
        item.setCategory(request.category());
        item.setSubCategory(request.subCategory());
        item.setSeason(request.season());
        item.setOccasion(request.occasion());

        // Neues Bild hat Vorrang
        if (image != null && !image.isEmpty()) {

            imageService.setImage(item, image);

        } else if (removeImage) {

            imageService.removeImage(item);

        }

        Item updatedItem = itemRepository.save(item);

        return mapToResponse(updatedItem);
    }
}
