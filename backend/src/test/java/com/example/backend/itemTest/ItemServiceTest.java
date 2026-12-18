
package com.example.backend.itemTest;

import com.example.backend.item.dto.ItemRequest;
import com.example.backend.item.dto.ItemResponse;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;
import com.example.backend.item.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ItemService itemService;

    private static final String EMAIL = "test@test.de";

    // ==========================================
    // HILFSMETHODEN FÜR TESTDATEN
    // ==========================================

    /** Erstellt einen Testbenutzer. */
    private User createTestUser(Long id, String email) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        user.setEmail(email);
        return user;
    }

    /** Erstellt ein Test-Kleidungsstück. */
    private Item createTestItem(Long id, User owner) {
        Item item = new Item();

        ReflectionTestUtils.setField(item, "id", id);

        item.setName("Weiße Bluse");
        item.setColor("Weiß");
        item.setPrice(new BigDecimal("49.99"));
        item.setDescription("Eine weiße Sommerbluse");
        item.setOwner(owner);
        item.setBorrowed(false);

        return item;
    }

    /** Erstellt eine Beispielanfrage. */
    private ItemRequest createTestRequest() {
        return new ItemRequest(
                "Schwarze Hose",
                "Schwarz",
                new BigDecimal("59.99"),
                "Elegante Stoffhose",
                null,
                null,
                null,
                null
        );
    }

    /** Prüft die wichtigsten Werte einer ItemResponse. */
    private void assertItemResponse(ItemResponse response) {
        assertEquals(10L, response.id());
        assertEquals("Weiße Bluse", response.name());
        assertEquals("Weiß", response.color());
        assertEquals(new BigDecimal("49.99"), response.price());
        assertEquals("Eine weiße Sommerbluse", response.description());
        assertFalse(response.borrowed());
        assertEquals(1L, response.ownerId());
    }

    // ==========================================
    // CREATE – ITEM ERSTELLEN
    // ==========================================

    /** Prüft das erfolgreiche Erstellen eines Items. */
    @Test
    void shouldCreateItem() {

        // Arrange
        User user = createTestUser(1L, EMAIL);
        ItemRequest request = createTestRequest();

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(itemRepository.save(any(Item.class)))
                .thenAnswer(invocation -> {
                    Item item = invocation.getArgument(0);
                    ReflectionTestUtils.setField(item, "id", 10L);
                    return item;
                });

        // Act
        ItemResponse response = itemService.createItem(request, EMAIL);

        // Assert
        assertEquals(10L, response.id());
        assertEquals("Schwarze Hose", response.name());
        assertEquals("Schwarz", response.color());
        assertEquals(new BigDecimal("59.99"), response.price());
        assertEquals("Elegante Stoffhose", response.description());
        assertFalse(response.borrowed());
        assertEquals(1L, response.ownerId());

        verify(userRepository).findByEmail(EMAIL);
        verify(itemRepository).save(any(Item.class));
    }

    /** Prüft das Erstellen ohne vorhandenen Benutzer. */
    @Test
    void shouldRejectCreateWhenUserDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.createItem(createTestRequest(), EMAIL)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(itemRepository, never()).save(any());
    }

    // ==========================================
    // UPDATE – ITEM BEARBEITEN
    // ==========================================

    /** Prüft das erfolgreiche Bearbeiten eines Items. */
    @Test
    void shouldUpdateItem() {

        // Arrange
        User user = createTestUser(1L, EMAIL);
        Item item = createTestItem(10L, user);

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        when(itemRepository.save(any(Item.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        ItemResponse response = itemService.updateItem(
                10L, createTestRequest(), EMAIL);

        // Assert
        assertEquals(10L, response.id());
        assertEquals("Schwarze Hose", response.name());
        assertEquals("Schwarz", response.color());
        assertEquals(new BigDecimal("59.99"), response.price());
        assertEquals("Elegante Stoffhose", response.description());
        assertEquals(1L, response.ownerId());

        verify(itemRepository).findById(10L);
        verify(itemRepository).save(item);
    }

    /** Prüft das Bearbeiten eines nicht existierenden Items. */
    @Test
    void shouldRejectUpdateWhenItemDoesNotExist() {

        when(itemRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.updateItem(
                        999L, createTestRequest(), EMAIL)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(itemRepository, never()).save(any());
    }

    /** Prüft, dass fremde Items nicht bearbeitet werden dürfen. */
    @Test
    void shouldRejectUpdateByAnotherUser() {

        User otherUser = createTestUser(2L, "other@test.de");
        Item item = createTestItem(10L, otherUser);

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.updateItem(
                        10L, createTestRequest(), EMAIL)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(itemRepository, never()).save(any());
    }

    // ==========================================
    // DELETE – ITEM LÖSCHEN
    // ==========================================

    /** Prüft das erfolgreiche Löschen eines Items. */
    @Test
    void shouldDeleteItem() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItem(10L, user);

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        itemService.deleteItem(10L, EMAIL);

        verify(itemRepository).findById(10L);
        verify(itemRepository).delete(item);
    }

    /** Prüft das Löschen eines nicht existierenden Items. */
    @Test
    void shouldRejectDeleteWhenItemDoesNotExist() {

        when(itemRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.deleteItem(999L, EMAIL)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(itemRepository, never()).delete(any(Item.class));
    }

    /** Prüft, dass fremde Items nicht gelöscht werden dürfen. */
    @Test
    void shouldRejectDeleteByAnotherUser() {

        User otherUser = createTestUser(2L, "other@test.de");
        Item item = createTestItem(10L, otherUser);

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.deleteItem(10L, EMAIL)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(itemRepository, never()).delete(any(Item.class));
    }

    // ==========================================
    // READ – ALLE EIGENEN ITEMS
    // ==========================================

    /** Prüft das Abrufen aller Items eines Benutzers. */
    @Test
    void shouldReturnItemsByUser() {

        User user = createTestUser(1L, EMAIL);

        Item first = createTestItem(10L, user);
        Item second = createTestItem(11L, user);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(itemRepository.findByOwnerId(1L))
                .thenReturn(List.of(first, second));

        List<ItemResponse> responses =
                itemService.getItemsByUser(EMAIL);

        assertEquals(2, responses.size());
        assertEquals(10L, responses.get(0).id());
        assertEquals(11L, responses.get(1).id());

        verify(userRepository).findByEmail(EMAIL);
        verify(itemRepository).findByOwnerId(1L);
    }

    /** Prüft das Abrufen ohne vorhandenen Benutzer. */
    @Test
    void shouldRejectGetItemsWhenUserDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.getItemsByUser(EMAIL)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verifyNoInteractions(itemRepository);
    }

    // ==========================================
    // READ – EINZELNES ITEM
    // ==========================================

    /** Prüft das erfolgreiche Abrufen eines eigenen Items. */
    @Test
    void shouldReturnItemById() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItem(10L, user);

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        ItemResponse response =
                itemService.getItemById(10L, EMAIL);

        assertItemResponse(response);

        verify(itemRepository).findById(10L);
    }

    /** Prüft das Abrufen eines nicht existierenden Items. */
    @Test
    void shouldRejectGetItemWhenItemDoesNotExist() {

        when(itemRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.getItemById(999L, EMAIL)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    /** Prüft, dass fremde Items nicht abgerufen werden dürfen. */
    @Test
    void shouldRejectGetItemByAnotherUser() {

        User otherUser = createTestUser(2L, "other@test.de");
        Item item = createTestItem(10L, otherUser);

        when(itemRepository.findById(10L))
                .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.getItemById(10L, EMAIL)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    // ==========================================
    // FILTER UND SORTIERUNG
    // ==========================================

    /** Prüft das erfolgreiche Filtern und Sortieren. */
    @Test
    void shouldReturnFilteredAndSortedItems() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItem(10L, user);

        Sort sort = Sort.by(Sort.Direction.ASC, "name");

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        when(itemRepository.findFilteredItems(
                1L, Category.TOP, "Weiß",
                Season.SUMMER, Occasion.UNI,
                false, sort))
                .thenReturn(List.of(item));

        List<ItemResponse> responses =
                itemService.getFilteredItemsByUser(
                        EMAIL,
                        Category.TOP,
                        "Weiß",
                        Season.SUMMER,
                        Occasion.UNI,
                        false,
                        "name",
                        "ASC"
                );

        assertEquals(1, responses.size());
        assertItemResponse(responses.get(0));

        verify(itemRepository).findFilteredItems(
                1L, Category.TOP, "Weiß",
                Season.SUMMER, Occasion.UNI,
                false, sort);
    }

    /** Prüft ein ungültiges Sortierfeld. */
    @Test
    void shouldRejectInvalidSortField() {

        User user = createTestUser(1L, EMAIL);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.getFilteredItemsByUser(
                        EMAIL, null, null, null, null,
                        null, "invalidField", "ASC")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(itemRepository, never()).findFilteredItems(
                anyLong(), any(), any(), any(), any(), any(), any());
    }

    /** Prüft eine ungültige Sortierrichtung. */
    @Test
    void shouldRejectInvalidSortDirection() {

        User user = createTestUser(1L, EMAIL);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.getFilteredItemsByUser(
                        EMAIL, null, null, null, null,
                        null, "name", "INVALID")
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(itemRepository, never()).findFilteredItems(
                anyLong(), any(), any(), any(), any(), any(), any());
    }

    /** Prüft das Filtern ohne vorhandenen Benutzer. */
    @Test
    void shouldRejectFilterWhenUserDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> itemService.getFilteredItemsByUser(
                        EMAIL, null, null, null, null,
                        null, "name", "ASC")
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verifyNoInteractions(itemRepository);
    }
}
