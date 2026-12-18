package com.example.backend.combinationTest;
import com.example.backend.item.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import com.example.backend.combination.CombinationRepository;
import com.example.backend.combination.CombinationService;
import com.example.backend.item.ItemRepository;
import com.example.backend.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.backend.combination.Combination;
import com.example.backend.combination.dto.CombinationResponse;
import com.example.backend.user.User;
import com.example.backend.item.Item;
import com.example.backend.item.Season;
import com.example.backend.item.Occasion;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import com.example.backend.combination.dto.CombinationRequest;

@ExtendWith(MockitoExtension.class)
class CombinationServiceTest {

    @Mock
    private CombinationRepository combinationRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CombinationService combinationService;

    /** Prüft das Abrufen einer nicht existierenden Kombination. */
    @Test
    void shouldThrowNotFoundWhenCombinationDoesNotExist() {

        // Arrange: Test vorbereiten
        Long id = 999L;

        when(combinationRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act: Zu testende Methode ausführen, IL simuliert in Tests die ID des angemeldeten Benutzer
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.getCombinationById(id, 1L)        );

        // Assert: Erwartetes Ergebnis überprüfen
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(combinationRepository).findById(id);
    }
    /** Prüft das erfolgreiche Abrufen einer existierenden Kombination. */
    @Test
    void shouldReturnExistingCombination() {

        // Arrange: Testdaten vorbereiten
        Long id = 1L;

        User user = new User();
        ReflectionTestUtils.setField(user, "id", 1L);

        Item item = new Item();
        ReflectionTestUtils.setField(item, "id", 10L);

        Combination combination = new Combination();
        ReflectionTestUtils.setField(combination, "id", id);

        combination.setName("Sommer Outfit");
        combination.setDescription("Outfit für die Uni");
        combination.setSeason(Season.SUMMER);
        combination.setOccasion(Occasion.UNI);
        combination.setOwner(user);
        combination.setItems(List.of(item));

        // Simuliert eine vorhandene Kombination in der Datenbank
        when(combinationRepository.findById(id))
                .thenReturn(Optional.of(combination));

        // Act: Kombination abrufen
        CombinationResponse response =
                combinationService.getCombinationById(id, 1L);

        // Assert: Überprüft die zurückgegebenen Daten
        assertEquals(id, response.id());
        assertEquals("Sommer Outfit", response.name());
        assertEquals("Outfit für die Uni", response.description());
        assertEquals(Season.SUMMER, response.season());
        assertEquals(Occasion.UNI, response.occasion());
        assertEquals(1L, response.ownerId());
        assertEquals(List.of(10L), response.itemIds());

        verify(combinationRepository).findById(id);
    }
    /** Prüft, dass fremde Kombinationen nicht abgerufen werden können. */
    @Test
    void shouldThrowForbiddenWhenAccessingForeignCombination() {

        // Arrange
        Long id = 1L;

        User owner = new User();
        ReflectionTestUtils.setField(owner, "id", 1L);

        Combination combination = new Combination();
        combination.setOwner(owner);

        when(combinationRepository.findById(id))
                .thenReturn(Optional.of(combination));

        // Act: Benutzer 2 versucht, auf das Outfit von Benutzer 1 zuzugreifen
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.getCombinationById(id, 2L)
        );

        // Assert
        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }
    /** Prüft das erfolgreiche Erstellen einer neuen Kombination. */
    @Test
    void shouldCreateCombination() {

        // Arrange: Benutzer vorbereiten
        Long ownerId = 1L;

        User user = new User();
        ReflectionTestUtils.setField(user, "id", ownerId);

        // Kleidungsstück vorbereiten
        Item item = new Item();
        ReflectionTestUtils.setField(item, "id", 10L);
        item.setOwner(user);

        // Anfrage zum Erstellen einer Kombination
        CombinationRequest request = new CombinationRequest(
                "Sommer Outfit",
                "Outfit für die Uni",
                Occasion.UNI,
                Season.SUMMER,
                List.of(10L)
        );

        // Simuliert vorhandene Daten in der Datenbank
        when(userRepository.findById(ownerId))
                .thenReturn(Optional.of(user));

        when(itemRepository.findAllById(request.itemIds()))
                .thenReturn(List.of(item));

        // Simuliert das Speichern und die Vergabe einer ID
        when(combinationRepository.save(any(Combination.class)))
                .thenAnswer(invocation -> {
                    Combination combination = invocation.getArgument(0);
                    ReflectionTestUtils.setField(combination, "id", 100L);
                    return combination;
                });

        // Act: Kombination erstellen
        CombinationResponse response =
                combinationService.createCombination(request, ownerId);

        // Assert: Ergebnis überprüfen
        assertEquals(100L, response.id());
        assertEquals("Sommer Outfit", response.name());
        assertEquals("Outfit für die Uni", response.description());
        assertEquals(Occasion.UNI, response.occasion());
        assertEquals(Season.SUMMER, response.season());
        assertEquals(ownerId, response.ownerId());
        assertEquals(List.of(10L), response.itemIds());

        // Prüft, ob die Kombination gespeichert wurde
        verify(combinationRepository).save(any(Combination.class));
    }
    // ==========================================
    // HILFSMETHODEN FÜR TESTDATEN
    // ==========================================

    /** Erstellt einen Testbenutzer mit einer vorgegebenen ID. */
    private User createTestUser(Long id) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    /** Erstellt ein Test-Kleidungsstück. */
    private Item createTestItem(Long id, User owner) {
        Item item = new Item();
        ReflectionTestUtils.setField(item, "id", id);
        item.setOwner(owner);
        return item;
    }

    /** Erstellt eine Testkombination. */
    private Combination createTestCombination(Long id, User owner) {
        Combination combination = new Combination();
        ReflectionTestUtils.setField(combination, "id", id);
        combination.setName("Test Outfit");
        combination.setOwner(owner);
        return combination;
    }

    /** Erstellt eine Beispielanfrage für eine Kombination. */
    private CombinationRequest createTestRequest() {
        return new CombinationRequest(
                "Neues Outfit",
                "Testbeschreibung",
                Occasion.UNI,
                Season.SUMMER,
                List.of(10L)
        );
    }

    /** Erstellt ein Kleidungsstück für automatische Outfit-Vorschläge. */
    private Item createSuggestionItem(
            Long id, Category category, String color,
            Season season, Occasion occasion, boolean borrowed) {

        Item item = createTestItem(id, createTestUser(1L));
        item.setCategory(category);
        item.setColor(color);
        item.setSeason(season);
        item.setOccasion(occasion);
        item.setBorrowed(borrowed);

        return item;
    }


// ==========================================
// CREATE – FEHLERFÄLLE
// ==========================================

    /** Prüft das Erstellen einer Kombination ohne vorhandenen Benutzer. */
    @Test
    void shouldRejectCombinationWhenUserDoesNotExist() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.createCombination(
                        createTestRequest(), 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(combinationRepository, never()).save(any());
    }

    /** Prüft das Erstellen mit einer ungültigen Kleidungs-ID. */
    @Test
    void shouldRejectInvalidItemIds() {

        User user = createTestUser(1L);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(itemRepository.findAllById(List.of(10L)))
                .thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.createCombination(
                        createTestRequest(), 1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(combinationRepository, never()).save(any());
    }

    /** Prüft, dass fremde Kleidungsstücke nicht verwendet werden dürfen. */
    @Test
    void shouldRejectItemsFromAnotherUser() {

        User owner = createTestUser(1L);
        User otherUser = createTestUser(2L);

        Item item = createTestItem(10L, otherUser);

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(owner));

        when(itemRepository.findAllById(List.of(10L)))
                .thenReturn(List.of(item));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.createCombination(
                        createTestRequest(), 1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(combinationRepository, never()).save(any());
    }


// ==========================================
// READ – KOMBINATIONEN EINES USERS
// ==========================================

    /** Prüft das Abrufen aller Kombinationen eines Benutzers. */
    @Test
    void shouldReturnCombinationsByUser() {

        User user = createTestUser(1L);

        Combination first = createTestCombination(10L, user);
        Combination second = createTestCombination(11L, user);

        when(combinationRepository.findByOwnerId(1L))
                .thenReturn(List.of(first, second));

        List<CombinationResponse> responses =
                combinationService.getCombinationsByUser(1L);

        assertEquals(2, responses.size());
        assertEquals(10L, responses.get(0).id());
        assertEquals(11L, responses.get(1).id());

        verify(combinationRepository).findByOwnerId(1L);
    }


// ==========================================
// UPDATE – KOMBINATION BEARBEITEN
// ==========================================

    /** Prüft das erfolgreiche Bearbeiten einer Kombination. */
    @Test
    void shouldUpdateCombination() {

        User user = createTestUser(1L);
        Item item = createTestItem(10L, user);
        Combination combination = createTestCombination(5L, user);

        when(combinationRepository.findById(5L))
                .thenReturn(Optional.of(combination));

        when(itemRepository.findAllById(List.of(10L)))
                .thenReturn(List.of(item));

        when(combinationRepository.save(any(Combination.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CombinationResponse response =
                combinationService.updateCombination(
                        5L, createTestRequest(), 1L);

        assertEquals(5L, response.id());
        assertEquals("Neues Outfit", response.name());
        assertEquals("Testbeschreibung", response.description());
        assertEquals(Season.SUMMER, response.season());
        assertEquals(Occasion.UNI, response.occasion());
        assertEquals(List.of(10L), response.itemIds());

        verify(combinationRepository).save(combination);
    }

    /** Prüft das Bearbeiten einer nicht existierenden Kombination. */
    @Test
    void shouldRejectUpdateWhenCombinationDoesNotExist() {

        when(combinationRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.updateCombination(
                        999L, createTestRequest(), 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(combinationRepository, never()).save(any());
    }

    /** Prüft, dass fremde Kombinationen nicht bearbeitet werden dürfen. */
    @Test
    void shouldRejectUpdateByAnotherUser() {

        User otherUser = createTestUser(2L);
        Combination combination = createTestCombination(5L, otherUser);

        when(combinationRepository.findById(5L))
                .thenReturn(Optional.of(combination));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.updateCombination(
                        5L, createTestRequest(), 1L)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verify(combinationRepository, never()).save(any());
    }

    /** Prüft ungültige Kleidungs-IDs beim Bearbeiten. */
    @Test
    void shouldRejectUpdateWithInvalidItemIds() {

        User user = createTestUser(1L);
        Combination combination = createTestCombination(5L, user);

        when(combinationRepository.findById(5L))
                .thenReturn(Optional.of(combination));

        when(itemRepository.findAllById(List.of(10L)))
                .thenReturn(List.of());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.updateCombination(
                        5L, createTestRequest(), 1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(combinationRepository, never()).save(any());
    }

    /** Prüft fremde Kleidungsstücke beim Bearbeiten. */
    @Test
    void shouldRejectUpdateWithForeignItems() {

        User user = createTestUser(1L);
        User otherUser = createTestUser(2L);

        Combination combination = createTestCombination(5L, user);
        Item item = createTestItem(10L, otherUser);

        when(combinationRepository.findById(5L))
                .thenReturn(Optional.of(combination));

        when(itemRepository.findAllById(List.of(10L)))
                .thenReturn(List.of(item));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.updateCombination(
                        5L, createTestRequest(), 1L)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(combinationRepository, never()).save(any());
    }


// ==========================================
// DELETE – KOMBINATION LÖSCHEN
// ==========================================

    /** Prüft das erfolgreiche Löschen einer Kombination. */
    @Test
    void shouldDeleteCombination() {

        User user = createTestUser(1L);
        Combination combination = createTestCombination(5L, user);

        when(combinationRepository.findById(5L))
                .thenReturn(Optional.of(combination));

        combinationService.deleteCombination(5L, 1L);

        verify(combinationRepository).delete(combination);
    }

    /** Prüft das Löschen einer nicht vorhandenen Kombination. */
    @Test
    void shouldRejectDeleteWhenCombinationDoesNotExist() {

        when(combinationRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.deleteCombination(999L, 1L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(combinationRepository, never()).delete(any(Combination.class));
    }

    /** Prüft, dass fremde Kombinationen nicht gelöscht werden dürfen. */
    @Test
    void shouldRejectDeleteByAnotherUser() {

        User otherUser = createTestUser(2L);
        Combination combination = createTestCombination(5L, otherUser);

        when(combinationRepository.findById(5L))
                .thenReturn(Optional.of(combination));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.deleteCombination(5L, 1L)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());

        verify(combinationRepository, never()).delete(any(Combination.class));
    }


// ==========================================
// PAGINATION UND FILTERUNG
// ==========================================

    /** Prüft Pagination und die Weitergabe aller drei Filter. */
    @Test
    void shouldReturnFilteredAndPaginatedCombinations() {

        User user = createTestUser(1L);
        Combination combination = createTestCombination(5L, user);

        combination.setName("Sommer Outfit");
        combination.setSeason(Season.SUMMER);
        combination.setOccasion(Occasion.UNI);

        PageRequest pageRequest = PageRequest.of(
                0, 2, Sort.by("id").ascending());

        Page<Combination> result = new PageImpl<>(
                List.of(combination), pageRequest, 1);

        when(combinationRepository.findFilteredCombinations(
                1L, "Sommer", Season.SUMMER,
                Occasion.UNI, pageRequest))
                .thenReturn(result);

        Page<CombinationResponse> response =
                combinationService.getPaginatedCombinations(
                        1L, 0, 2, "Sommer",
                        Season.SUMMER, Occasion.UNI);

        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getNumber());
        assertEquals(2, response.getSize());
        assertEquals("Sommer Outfit", response.getContent().get(0).name());

        verify(combinationRepository).findFilteredCombinations(
                1L, "Sommer", Season.SUMMER,
                Occasion.UNI, pageRequest);
    }

    /** Prüft verschiedene ungültige Pagination-Parameter. */
    @ParameterizedTest
    @CsvSource({
            "-1, 5",
            "0, 0",
            "0, -1",
            "0, 101"
    })
    void shouldRejectInvalidPaginationParameters(int page, int size) {

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> combinationService.getPaginatedCombinations(
                        1L, page, size, "", null, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verifyNoInteractions(combinationRepository);
    }


// ==========================================
// AUTOMATISCHE OUTFIT-GENERIERUNG
// ==========================================

    /** Prüft Kategorien, Jahreszeit, Anlass und ausgeliehene Kleidung. */
    @Test
    void shouldGenerateMatchingOutfit() {

        Item top = createSuggestionItem(
                1L, Category.TOP, "Weiß",
                Season.SUMMER, Occasion.UNI, false);

        Item bottom = createSuggestionItem(
                2L, Category.BOTTOM, "Schwarz",
                Season.ALL_SEASONS, Occasion.UNI, false);

        Item shoes = createSuggestionItem(
                3L, Category.SHOES, "Beige",
                Season.SUMMER, Occasion.UNI, false);

        Item borrowedTop = createSuggestionItem(
                4L, Category.TOP, "Weiß",
                Season.SUMMER, Occasion.UNI, true);

        Item winterTop = createSuggestionItem(
                5L, Category.TOP, "Weiß",
                Season.WINTER, Occasion.UNI, false);

        Item partyTop = createSuggestionItem(
                6L, Category.TOP, "Weiß",
                Season.SUMMER, Occasion.PARTY, false);

        when(itemRepository.findByOwnerId(1L))
                .thenReturn(List.of(
                        top, bottom, shoes,
                        borrowedTop, winterTop, partyTop));

        List<List<Long>> suggestions =
                combinationService.suggestCombinations(
                        1L, Season.SUMMER, Occasion.UNI);

        assertEquals(List.of(List.of(1L, 2L, 3L)), suggestions);
    }

    /** Prüft die Generierung eines Outfits mit einem Kleid. */
    @Test
    void shouldGenerateFullBodyOutfit() {

        Item dress = createSuggestionItem(
                1L, Category.FULL_BODY, "Rot",
                Season.SUMMER, Occasion.DATE, false);

        Item shoes = createSuggestionItem(
                2L, Category.SHOES, "Red",
                Season.SUMMER, Occasion.DATE, false);

        when(itemRepository.findByOwnerId(1L))
                .thenReturn(List.of(dress, shoes));

        List<List<Long>> suggestions =
                combinationService.suggestCombinations(
                        1L, Season.SUMMER, Occasion.DATE);

        assertEquals(List.of(List.of(1L, 2L)), suggestions);
    }

    /** Prüft den Ausschluss nicht kompatibler Farben. */
    @Test
    void shouldRejectIncompatibleColors() {

        Item top = createSuggestionItem(
                1L, Category.TOP, "Rot",
                Season.SUMMER, Occasion.UNI, false);

        Item bottom = createSuggestionItem(
                2L, Category.BOTTOM, "Blau",
                Season.SUMMER, Occasion.UNI, false);

        when(itemRepository.findByOwnerId(1L))
                .thenReturn(List.of(top, bottom));

        List<List<Long>> suggestions =
                combinationService.suggestCombinations(
                        1L, Season.SUMMER, Occasion.UNI);

        assertTrue(suggestions.isEmpty());
    }
}