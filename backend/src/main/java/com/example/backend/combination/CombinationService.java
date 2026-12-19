package com.example.backend.combination;

import com.example.backend.combination.dto.CombinationRequest;
import com.example.backend.combination.dto.CombinationResponse;
import com.example.backend.item.Item;
import com.example.backend.item.ItemRepository;
import com.example.backend.item.Category;
import com.example.backend.item.Season;
import com.example.backend.item.Occasion;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Set;
import java.util.Comparator;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Service
public class CombinationService {

    private final CombinationRepository combinationRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    /** Initialisiert die benötigten Repositories. */
    public CombinationService(
            CombinationRepository combinationRepository,
            ItemRepository itemRepository,
            UserRepository userRepository) {

        this.combinationRepository = combinationRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    // ==========================================
    // CREATE
    // ==========================================

    /** Erstellt eine neue Kombination. */
    @Transactional
    public CombinationResponse createCombination(
            CombinationRequest request, Long ownerId) {

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "User not found"));

        List<Item> items = itemRepository.findAllById(request.itemIds());

        if (items.size() != request.itemIds().size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid item IDs");
        }

        for (Item item : items) {
            if (!item.getOwner().getId().equals(ownerId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Item belongs to another user");
            }
        }
    // IDs der angefragten Kleidungsstücke
        Set<Long> requestedItemIds = Set.copyOf(request.itemIds());

    // Prüft, ob der Nutzer diese Kombination bereits gespeichert hat
        boolean alreadyExists = combinationRepository.findByOwnerId(ownerId)
                .stream()
                .anyMatch(existing ->
                        Set.copyOf(existing.getItems()
                                        .stream()
                                        .map(Item::getId)
                                        .toList())
                                .equals(requestedItemIds)
                );

        if (alreadyExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Outfit bereits vorhanden"
            );
        }
        Combination combination = new Combination();


        combination.setName(request.name());
        combination.setDescription(request.description());
        combination.setOccasion(request.occasion());
        combination.setSeason(request.season());
        combination.setOwner(owner);
        combination.setItems(items);

        Combination savedCombination =
                combinationRepository.save(combination);

        return mapToResponse(savedCombination);
    }

    // ==========================================
    // READ
    // ==========================================

    /** Ruft alle Kombinationen eines Nutzers ab. */
    @Transactional(readOnly = true)
    public List<CombinationResponse> getCombinationsByUser(Long ownerId) {

        return combinationRepository.findByOwnerId(ownerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    /** Ruft gespeicherte Kombinationen seitenweise und gefiltert ab. */
    @Transactional(readOnly = true)
    public Page<CombinationResponse> getPaginatedCombinations(
            Long ownerId, int page, int size,
            String name, Season season, Occasion occasion) {

        // Überprüft die übergebenen Seitenparameter
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }

        // Legt Seitennummer, Seitengröße und Sortierung fest
        PageRequest pageRequest = PageRequest.of(
                page, size, Sort.by("id").ascending());

        // Filtert die Kombinationen und lädt die angeforderte Seite
        return combinationRepository.findFilteredCombinations(
                        ownerId, name, season, occasion, pageRequest)
                .map(this::mapToResponse);
    }

    /** Ruft eine einzelne Kombination des angemeldeten Benutzers ab. */
    @Transactional(readOnly = true)
    public CombinationResponse getCombinationById(Long id, Long ownerId) {

        Combination combination = combinationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Combination not found"));

        // Prüft, ob die Kombination dem angemeldeten Benutzer gehört
        if (!combination.getOwner().getId().equals(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        return mapToResponse(combination);
    }

    // ==========================================
    // UPDATE
    // ==========================================

    /** Bearbeitet eine bestehende Kombination. */
    @Transactional
    public CombinationResponse updateCombination(
            Long id, CombinationRequest request, Long ownerId) {

        Combination combination = combinationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Combination not found"));

        if (!combination.getOwner().getId().equals(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        List<Item> items = itemRepository.findAllById(request.itemIds());

        if (items.size() != request.itemIds().size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid item IDs");
        }

        for (Item item : items) {
            if (!item.getOwner().getId().equals(ownerId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Item belongs to another user");
            }
        }
        // Prüft, ob die neue Kombination bereits existiert
        Set<Long> requestedItemIds = Set.copyOf(request.itemIds());

        boolean alreadyExists = combinationRepository.findByOwnerId(ownerId)
                .stream()
                .filter(existing -> !existing.getId().equals(id))
                .anyMatch(existing ->
                        Set.copyOf(existing.getItems()
                                        .stream()
                                        .map(Item::getId)
                                        .toList())
                                .equals(requestedItemIds)
                );

        if (alreadyExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Outfit bereits vorhanden"
            );
        }


        combination.setName(request.name());
        combination.setDescription(request.description());
        combination.setOccasion(request.occasion());
        combination.setSeason(request.season());
        combination.setItems(items);

        Combination updatedCombination =
                combinationRepository.save(combination);

        return mapToResponse(updatedCombination);
    }

    // ==========================================
    // DELETE
    // ==========================================

    /** Löscht eine bestehende Kombination. */
    @Transactional
    public void deleteCombination(Long id, Long ownerId) {

        Combination combination = combinationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Combination not found"));

        if (!combination.getOwner().getId().equals(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        combinationRepository.delete(combination);
    }

    // ==========================================
    // AUTOMATISCHE OUTFIT-VORSCHLÄGE
    // ==========================================

    /** Generiert Outfit-Vorschläge nach Jahreszeit und Anlass. */
    @Transactional(readOnly = true)
    public List<List<Long>> suggestCombinations(
            Long ownerId, Season season, Occasion occasion) {

        // Verfügbare und passende Kleidungsstücke abrufen
        List<Item> items = itemRepository.findByOwnerId(ownerId)
                .stream()
                .filter(item -> !item.isBorrowed())
                .filter(item -> season == null
                        || item.getSeason() == season
                        || item.getSeason() == Season.ALL_SEASONS)
                .filter(item -> occasion == null
                        || item.getOccasion() == occasion)
                .sorted(Comparator.comparing(Item::getId))
                .toList();

        // Kleidungsstücke nach Kategorien aufteilen
        List<Item> tops = filterByCategory(items, Category.TOP);
        List<Item> bottoms = filterByCategory(items, Category.BOTTOM);
        List<Item> shoes = filterByCategory(items, Category.SHOES);
        List<Item> fullBody = filterByCategory(items, Category.FULL_BODY);
        List<Item> jewelry = filterByCategory(items, Category.JEWELRY);
        List<Item> accessories = filterByCategory(items, Category.ACCESSORIES);

        List<List<Long>> suggestions = new ArrayList<>();

        // Variante 1: Oberteil + Unterteil
        for (Item top : tops) {
            for (Item bottom : bottoms) {

                if (colorsMatch(top, bottom)) {

                    addOutfitSuggestions(
                            List.of(top, bottom),
                            shoes,
                            jewelry,
                            accessories,
                            suggestions
                    );
                }
            }
        }

        // Variante 2: Ganzkörperkleidung
        for (Item clothing : fullBody) {

            addOutfitSuggestions(
                    List.of(clothing),
                    shoes,
                    jewelry,
                    accessories,
                    suggestions
            );
        }

        return suggestions;
    }

    // ==========================================
    // HILFSMETHODEN FÜR OUTFIT-VORSCHLÄGE
    // ==========================================

    /** Filtert Kleidungsstücke nach einer Kategorie. */
    private List<Item> filterByCategory(
            List<Item> items, Category category) {

        return items.stream()
                .filter(item -> item.getCategory() == category)
                .toList();
    }

    /** Ergänzt ein Grundoutfit um passende Schuhe. */
    private void addOutfitSuggestions(
            List<Item> baseOutfit,
            List<Item> shoes,
            List<Item> jewelry,
            List<Item> accessories,
            List<List<Long>> suggestions) {

        List<Item> matchingShoes = shoes.stream()
                .filter(shoe -> matchesOutfit(shoe, baseOutfit))
                .toList();

        // Falls keine passenden Schuhe vorhanden sind
        if (matchingShoes.isEmpty()) {

            addFinalOutfit(
                    baseOutfit,
                    jewelry,
                    accessories,
                    suggestions
            );

        } else {

            // Ein Vorschlag pro passendem Paar Schuhe
            for (Item shoe : matchingShoes) {

                List<Item> outfit = new ArrayList<>(baseOutfit);
                outfit.add(shoe);

                addFinalOutfit(
                        outfit,
                        jewelry,
                        accessories,
                        suggestions
                );
            }
        }
    }

    /** Ergänzt Schmuck und Accessoires und erzeugt die ID-Liste. */
    private void addFinalOutfit(
            List<Item> baseOutfit,
            List<Item> jewelry,
            List<Item> accessories,
            List<List<Long>> suggestions) {

        List<Item> outfit = new ArrayList<>(baseOutfit);

        // Erstes passendes Schmuckstück ergänzen
        jewelry.stream()
                .filter(item -> matchesOutfit(item, outfit))
                .findFirst()
                .ifPresent(outfit::add);

        // Erstes passendes Accessoire ergänzen
        accessories.stream()
                .filter(item -> matchesOutfit(item, outfit))
                .findFirst()
                .ifPresent(outfit::add);

        // Outfit in eine Liste von Item-IDs umwandeln
        List<Long> itemIds = outfit.stream()
                .map(Item::getId)
                .toList();

        suggestions.add(itemIds);
    }

    /** Prüft, ob ein Item farblich zum gesamten Outfit passt. */
    private boolean matchesOutfit(Item item, List<Item> outfit) {

        return outfit.stream()
                .allMatch(existingItem -> colorsMatch(item, existingItem));
    }

    /** Prüfe anhand einfacher Regeln, ob zwei Farben zusammenpassen. */
    private boolean colorsMatch(Item first, Item second) {

        String color1 = normalizeColor(first.getColor());
        String color2 = normalizeColor(second.getColor());

        Set<String> neutralColors = Set.of(
                "black", "white", "gray", "beige", "cream"
        );

        // Fehlende Farben schließen ein Item nicht aus
        if (color1.isBlank() || color2.isBlank()) {
            return true;
        }

        // Gleiche oder neutrale Farben erlauben
        return color1.equals(color2)
                || neutralColors.contains(color1)
                || neutralColors.contains(color2);
    }

    /** Vereinheitlicht deutsche und englische Farbbezeichnungen. */
    private String normalizeColor(String color) {

        if (color == null) {
            return "";
        }

        return switch (color.trim().toLowerCase(Locale.ROOT)) {

            case "schwarz" -> "black";
            case "weiß", "weiss" -> "white";
            case "grau", "grey" -> "gray";
            case "rot" -> "red";
            case "blau" -> "blue";
            case "grün", "gruen" -> "green";
            case "gelb" -> "yellow";
            case "braun" -> "brown";
            case "rosa" -> "pink";
            case "lila", "violett" -> "purple";
            case "creme" -> "cream";
            case "golden" -> "gold";
            case "silber" -> "silver";

            default -> color.trim().toLowerCase(Locale.ROOT);
        };
    }

    // ==========================================
    // DTO MAPPING
    // ==========================================

    /** Wandelt eine Entity in ein Response-DTO um. */
    private CombinationResponse mapToResponse(Combination combination) {

        return new CombinationResponse(
                combination.getId(),
                combination.getName(),
                combination.getDescription(),
                combination.getOccasion(),
                combination.getSeason(),
                combination.getOwner().getId(),
                combination.getItems()
                        .stream()
                        .map(Item::getId)
                        .toList()
        );
    }
}
/**
Kleidungsstücke aus der Datenbank laden
                 ↓
Ausgeliehene Kleidung ausschließen
                 ↓
Jahreszeit und Anlass filtern
                 ↓
Nach Kategorien aufteilen
                 ↓
                         ┌─────────┴─────────┐
                         ↓                   ↓
Oberteil + Unterteil    Kleid / Jumpsuit
       ↓                   ↓
               └─────────┬─────────┘
               ↓
Farben überprüfen
                 ↓
Schuhe ergänzen
                 ↓
Schmuck ergänzen
                 ↓
Accessoires ergänzen
                 ↓
Outfit-Vorschläge

 */