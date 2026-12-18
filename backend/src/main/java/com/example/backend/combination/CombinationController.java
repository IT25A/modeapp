package com.example.backend.combination;

import com.example.backend.combination.dto.CombinationRequest;
import com.example.backend.combination.dto.CombinationResponse;
import com.example.backend.item.Season;
import com.example.backend.item.Occasion;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.web.PagedModel;
import java.util.List;
import org.springframework.security.core.Authentication;
import com.example.backend.user.UserService;

@RestController
@RequestMapping("/api/combinations")
public class CombinationController
{

    private final CombinationService combinationService;
    private final UserService userService;

    public CombinationController(
            CombinationService combinationService,
            UserService userService) {

        this.combinationService = combinationService;
        this.userService = userService;
    }

    // Ermittelt die ID des angemeldeten Benutzers
    private Long getOwnerId(Authentication authentication) {
        return userService.getUserByEmail(authentication.getName()).id();
    }

    /** Erstellt eine Kombination für den angemeldeten Benutzer. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CombinationResponse createCombination(
            @Valid @RequestBody CombinationRequest request,
            Authentication authentication) {

        return combinationService.createCombination(
                request, getOwnerId(authentication));
    }

    /** Alle Kombinationen eines Nutzers abrufen. */
    /** Alle eigenen Kombinationen abrufen. */
    @GetMapping(value = "/mine", params = "!page")
    public List<CombinationResponse> getCombinationsByUser(
            Authentication authentication) {

        return combinationService.getCombinationsByUser(
                getOwnerId(authentication));
    }

    /** Eigene Kombinationen mit Pagination und Filtern abrufen. */
    @GetMapping(value = "/mine", params = "page")
    public PagedModel<CombinationResponse> getPaginatedCombinations(
            Authentication authentication,
            @RequestParam int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "") String name,
            @RequestParam(required = false) Season season,
            @RequestParam(required = false) Occasion occasion) {

        return new PagedModel<>(
                combinationService.getPaginatedCombinations(
                        getOwnerId(authentication),
                        page, size, name, season, occasion)
        );
    }

    /** Einzelne eigene Kombination abrufen. */
    @GetMapping("/{id}")
    public CombinationResponse getCombinationById(
            @PathVariable Long id,
            Authentication authentication) {

        return combinationService.getCombinationById(
                id, getOwnerId(authentication));
    }

    /** Eigene Kombination bearbeiten. */
    @PutMapping("/{id}")
    public CombinationResponse updateCombination(
            @PathVariable Long id,
            @Valid @RequestBody CombinationRequest request,
            Authentication authentication) {

        return combinationService.updateCombination(
                id, request, getOwnerId(authentication));
    }

    /** Eigene Kombination löschen. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCombination(
            @PathVariable Long id,
            Authentication authentication) {

        combinationService.deleteCombination(
                id, getOwnerId(authentication));
    }

    /** Outfit-Vorschläge für den angemeldeten Benutzer generieren. */
    @GetMapping("/suggestions")
    public List<List<Long>> getSuggestions(
            Authentication authentication,
            @RequestParam(required = false) Season season,
            @RequestParam(required = false) Occasion occasion) {

        return combinationService.suggestCombinations(
                getOwnerId(authentication), season, occasion);
    }
}