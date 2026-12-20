package com.example.backend.itemTest;

import com.example.backend.item.*;
import com.example.backend.item.dto.ItemRequest;
import com.example.backend.item.dto.ItemResponse;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;
import com.example.backend.friend.FriendshipService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Testet die Geschäftslogik des ItemService, einschließlich CRUD-Operationen,
 * Bildverwaltung, Zugriffsrechten sowie Filterung und Sortierung.
 */
@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FriendshipService friendshipService;

    @Mock
    private ImageService imageService;

    @InjectMocks
    private ItemService itemService;

    private static final String EMAIL = "test@test.de";
    private static final String OTHER_EMAIL = "other@test.de";

    private static final byte[] TEST_IMAGE = {
        (byte) 0xFF, (byte) 0xD8, (byte) 0xFF,
        0x01, 0x02, 0x03
    };

    // ==========================================
    // HILFSMETHODEN
    // ==========================================

    /** Erstellt einen Testbenutzer mit vorgegebener ID und E-Mail. */
    private User createTestUser(Long id, String email) {
        User user = new User();

        ReflectionTestUtils.setField(user, "id", id);

        user.setEmail(email);

        return user;
    }

    /** Erstellt ein Test-Item mit Beispieldaten und zugehörigem Besitzer. */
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

    /** Erstellt ein Test-Item mit einem hinterlegten JPEG-Bild. */
    private Item createTestItemWithImage(Long id, User owner) {
        Item item = createTestItem(id, owner);

        item.setImage(TEST_IMAGE.clone());
        item.setImageContentType("image/jpeg");

        return item;
    }

    /** Erstellt eine Beispielanfrage zum Erstellen oder Bearbeiten eines Items. */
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

    /** Erstellt eine Multipart-Datei für Bild-Uploads. */
    private MockMultipartFile createTestImageFile() {
        return new MockMultipartFile(
            "image",
            "test.jpg",
            "image/jpeg",
            TEST_IMAGE
        );
    }

    /** Prüft die erwarteten Eigenschaften einer ItemResponse ohne Bild. */
    private void assertItemResponse(ItemResponse response) {
        assertEquals(10L, response.id());
        assertEquals("Weiße Bluse", response.name());
        assertEquals("Weiß", response.color());
        assertEquals(new BigDecimal("49.99"), response.price());
        assertEquals(
            "Eine weiße Sommerbluse",
            response.description()
        );
        assertFalse(response.borrowed());
        assertEquals(1L, response.ownerId());

        assertFalse(response.hasImage());
        assertNull(response.imageUrl());
    }

    // ==========================================
    // CREATE – ITEM ERSTELLEN
    // ==========================================

    /** Prüft das Erstellen eines Items ohne Bild. */
    @Test
    void shouldCreateItemWithoutImage() {

        User user = createTestUser(1L, EMAIL);

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(user));

        when(itemRepository.save(any(Item.class)))
            .thenAnswer(invocation -> {
                Item item = invocation.getArgument(0);
                ReflectionTestUtils.setField(item, "id", 10L);
                return item;
            });

        ItemResponse response = itemService.createItem(
            createTestRequest(),
            EMAIL
        );

        assertEquals(10L, response.id());
        assertEquals("Schwarze Hose", response.name());
        assertEquals("Schwarz", response.color());
        assertEquals(new BigDecimal("59.99"), response.price());
        assertEquals("Elegante Stoffhose", response.description());
        assertFalse(response.borrowed());
        assertEquals(1L, response.ownerId());
        assertFalse(response.hasImage());
        assertNull(response.imageUrl());

        verify(userRepository).findByEmail(EMAIL);
        verify(itemRepository).save(any(Item.class));

        verify(imageService, never())
            .setImage(any(Item.class), any());
    }

    /** Prüft das Erstellen eines Items mit Bild. */
    @Test
    void shouldCreateItemWithImage() {

        User user = createTestUser(1L, EMAIL);
        MockMultipartFile image = createTestImageFile();

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(user));

        doAnswer(invocation -> {
            Item item = invocation.getArgument(0);

            item.setImage(TEST_IMAGE.clone());
            item.setImageContentType("image/jpeg");

            return null;
        }).when(imageService).setImage(
            any(Item.class),
            any()
        );

        when(itemRepository.save(any(Item.class)))
            .thenAnswer(invocation -> {
                Item item = invocation.getArgument(0);
                ReflectionTestUtils.setField(item, "id", 10L);
                return item;
            });

        ItemResponse response = itemService.createItem(
            createTestRequest(),
            EMAIL,
            image
        );

        assertEquals(10L, response.id());
        assertTrue(response.hasImage());
        assertEquals("/api/items/10/image", response.imageUrl());

        verify(imageService).setImage(
            any(Item.class),
            same(image)
        );

        verify(itemRepository).save(any(Item.class));
    }

    /** Prüft, dass ein Item nicht erstellt werden kann, wenn der Benutzer fehlt. */
    @Test
    void shouldRejectCreateWhenUserDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.createItem(
                createTestRequest(),
                EMAIL
            )
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verify(itemRepository, never()).save(any());
        verifyNoInteractions(imageService);
    }

    // ==========================================
    // UPDATE – ITEM BEARBEITEN
    // ==========================================

    /** Prüft das erfolgreiche Bearbeiten eines eigenen Items. */
    @Test
    void shouldUpdateItem() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItem(10L, user);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        when(itemRepository.save(any(Item.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.updateItem(
            10L,
            createTestRequest(),
            EMAIL
        );

        assertEquals(10L, response.id());
        assertEquals("Schwarze Hose", response.name());
        assertEquals("Schwarz", response.color());
        assertEquals(new BigDecimal("59.99"), response.price());
        assertEquals("Elegante Stoffhose", response.description());
        assertEquals(1L, response.ownerId());
        assertFalse(response.hasImage());

        verify(itemRepository).findById(10L);
        verify(itemRepository).save(item);

        verify(imageService, never())
            .setImage(any(Item.class), any());
    }

    /** Prüft, dass ein vorhandenes Bild durch einen neuen Upload ersetzt wird. */
    @Test
    void shouldReplaceExistingImageWhenNewImageIsUploaded() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItemWithImage(10L, user);

        MockMultipartFile newImage = createTestImageFile();

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        doAnswer(invocation -> {
            Item updatedItem = invocation.getArgument(0);

            updatedItem.setImage(new byte[] {1, 2, 3, 4});
            updatedItem.setImageContentType("image/jpeg");

            return null;
        }).when(imageService).setImage(
            any(Item.class),
            same(newImage)
        );

        when(itemRepository.save(any(Item.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.updateItem(
            10L,
            createTestRequest(),
            EMAIL,
            newImage
        );

        assertTrue(response.hasImage());
        assertEquals("/api/items/10/image", response.imageUrl());

        verify(imageService).setImage(item, newImage);
        verify(itemRepository).save(item);
    }

    /** Prüft, dass das vorhandene Bild erhalten bleibt, wenn kein neues hochgeladen wird. */
    @Test
    void shouldKeepExistingImageWhenNoNewImageIsUploaded() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItemWithImage(10L, user);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        when(itemRepository.save(any(Item.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.updateItem(
            10L,
            createTestRequest(),
            EMAIL,
            null
        );

        assertTrue(response.hasImage());
        assertEquals("/api/items/10/image", response.imageUrl());

        assertArrayEquals(TEST_IMAGE, item.getImage());
        assertEquals("image/jpeg", item.getImageContentType());

        verify(imageService, never())
            .setImage(any(Item.class), any());

        verify(itemRepository).save(item);
    }

    /** Prüft, dass ein nicht vorhandenes Item nicht bearbeitet werden kann. */
    @Test
    void shouldRejectUpdateWhenItemDoesNotExist() {

        when(itemRepository.findById(999L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.updateItem(
                999L,
                createTestRequest(),
                EMAIL
            )
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verify(itemRepository, never()).save(any());
    }

    /** Prüft, dass ein Item nicht von einem anderen Benutzer bearbeitet werden kann. */
    @Test
    void shouldRejectUpdateByAnotherUser() {

        User otherUser = createTestUser(2L, OTHER_EMAIL);
        Item item = createTestItem(10L, otherUser);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.updateItem(
                10L,
                createTestRequest(),
                EMAIL
            )
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verify(itemRepository, never()).save(any());
    }

    // ==========================================
    // IMAGE – BILD ABRUFEN
    // ==========================================

    /** Prüft den Abruf des eigenen Item-Bildes. */
    @Test
    void shouldReturnOwnItemImage() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItemWithImage(10L, user);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        Item result = itemService.getItemImage(10L, EMAIL);

        assertNotNull(result);
        assertArrayEquals(TEST_IMAGE, result.getImage());
        assertEquals("image/jpeg", result.getImageContentType());

        verify(itemRepository).findById(10L);
        verifyNoInteractions(friendshipService);
    }

    /** Prüft, dass Freunde auf die Bilder der Items zugreifen können. */
    @Test
    void shouldReturnImageOfFriend() {

        User currentUser = createTestUser(1L, EMAIL);
        User friend = createTestUser(2L, OTHER_EMAIL);

        Item item = createTestItemWithImage(10L, friend);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(currentUser));

        when(friendshipService.areFriends(currentUser, friend))
            .thenReturn(true);

        Item result = itemService.getItemImage(10L, EMAIL);

        assertNotNull(result);
        assertArrayEquals(TEST_IMAGE, result.getImage());

        verify(friendshipService).areFriends(currentUser, friend);
    }

    /** Prüft, dass Nicht-Freunde keinen Zugriff auf die Bilder anderer Benutzer haben. */
    @Test
    void shouldRejectImageAccessByNonFriend() {

        User currentUser = createTestUser(1L, EMAIL);
        User otherUser = createTestUser(2L, OTHER_EMAIL);

        Item item = createTestItemWithImage(10L, otherUser);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(currentUser));

        when(friendshipService.areFriends(currentUser, otherUser))
            .thenReturn(false);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getItemImage(10L, EMAIL)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );
    }

    /** Prüft, dass der Bildabruf bei einem nicht vorhandenen Item fehlschlägt. */
    @Test
    void shouldRejectImageAccessWhenItemDoesNotExist() {

        when(itemRepository.findById(999L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getItemImage(999L, EMAIL)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );
    }

    /** Prüft, dass der Bildabruf fehlschlägt, wenn das Item kein Bild besitzt. */
    @Test
    void shouldRejectImageAccessWhenItemHasNoImage() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItem(10L, user);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getItemImage(10L, EMAIL)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );
    }

    // ==========================================
    // IMAGE – BILD BEIM UPDATE ENTFERNEN
    // ==========================================

    /** Prüft, dass ein vorhandenes Bild bei gesetztem removeImage-Flag entfernt wird. */
    @Test
    void shouldRemoveExistingImageWhenRemoveImageIsTrue() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItemWithImage(10L, user);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        doAnswer(invocation -> {
            Item target = invocation.getArgument(0);
            target.setImage(null);
            target.setImageContentType(null);
            return null;
        }).when(imageService).removeImage(item);

        ItemResponse response = itemService.updateItem(
            10L, createTestRequest(), EMAIL, null, true
        );

        assertFalse(response.hasImage());
        assertNull(response.imageUrl());
        assertNull(item.getImage());
        assertNull(item.getImageContentType());
        verify(imageService).removeImage(item);
        verify(itemRepository).save(item);
    }

    /** Prüft, dass das Bild bei nicht gesetztem removeImage-Flag erhalten bleibt. */
    @Test
    void shouldNotRemoveImageWhenRemoveImageIsFalse() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItemWithImage(10L, user);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.updateItem(
            10L, createTestRequest(), EMAIL, null, false
        );

        assertTrue(response.hasImage());
        assertArrayEquals(TEST_IMAGE, item.getImage());
        assertEquals("image/jpeg", item.getImageContentType());
        verify(imageService, never()).removeImage(any());
        verify(itemRepository).save(item);
    }

    /** Prüft, dass ein neuer Bild-Upload Vorrang vor dem removeImage-Flag hat. */
    @Test
    void shouldPreferNewImageOverRemoveImageFlag() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItemWithImage(10L, user);
        MockMultipartFile newImage = createTestImageFile();

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));
        doAnswer(invocation -> {
            item.setImage(new byte[] {1, 2, 3, 4});
            item.setImageContentType("image/jpeg");
            return null;
        }).when(imageService).setImage(item, newImage);
        when(itemRepository.save(any(Item.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.updateItem(
            10L, createTestRequest(), EMAIL, newImage, true
        );

        assertTrue(response.hasImage());
        verify(imageService).setImage(item, newImage);
        verify(imageService, never()).removeImage(any());
    }

    // ==========================================
    // DELETE – ITEM LÖSCHEN
    // ==========================================

    /** Prüft das erfolgreiche Löschen eines eigenen Items. */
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

    /** Prüft, dass ein nicht vorhandenes Item nicht gelöscht werden kann. */
    @Test
    void shouldRejectDeleteWhenItemDoesNotExist() {

        when(itemRepository.findById(999L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.deleteItem(999L, EMAIL)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verify(itemRepository, never()).delete(any(Item.class));
    }

    /** Prüft, dass ein Item nicht von einem anderen Benutzer gelöscht werden kann. */
    @Test
    void shouldRejectDeleteByAnotherUser() {

        User otherUser = createTestUser(2L, OTHER_EMAIL);
        Item item = createTestItem(10L, otherUser);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.deleteItem(10L, EMAIL)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verify(itemRepository, never()).delete(any(Item.class));
    }

    // ==========================================
    // READ – ALLE EIGENEN ITEMS
    // ==========================================

    /** Prüft den Abruf aller Items eines Benutzers. */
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

        assertFalse(responses.get(0).hasImage());
        assertFalse(responses.get(1).hasImage());

        verify(userRepository).findByEmail(EMAIL);
        verify(itemRepository).findByOwnerId(1L);
    }

    /** Prüft, dass bei Items mit Bildern die Bildinformationen in der Response enthalten sind. */
    @Test
    void shouldReturnImageInformationForItemsWithImages() {

        User user = createTestUser(1L, EMAIL);

        Item item = createTestItemWithImage(10L, user);

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(user));

        when(itemRepository.findByOwnerId(1L))
            .thenReturn(List.of(item));

        List<ItemResponse> responses =
            itemService.getItemsByUser(EMAIL);

        assertEquals(1, responses.size());
        assertTrue(responses.get(0).hasImage());
        assertEquals(
            "/api/items/10/image",
            responses.get(0).imageUrl()
        );
    }

    /** Prüft, dass der Abruf der Items bei einem unbekannten Benutzer fehlschlägt. */
    @Test
    void shouldRejectGetItemsWhenUserDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getItemsByUser(EMAIL)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verifyNoInteractions(itemRepository);
    }

    // ==========================================
    // READ – EINZELNES ITEM
    // ==========================================

    /** Prüft den erfolgreichen Abruf eines eigenen Items anhand seiner ID. */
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

    /** Prüft, dass ein nicht vorhandenes Item nicht abgerufen werden kann. */
    @Test
    void shouldRejectGetItemWhenItemDoesNotExist() {

        when(itemRepository.findById(999L))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getItemById(999L, EMAIL)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );
    }

    /** Prüft, dass Benutzer keine einzelnen Items anderer Benutzer abrufen können. */
    @Test
    void shouldRejectGetItemByAnotherUser() {

        User otherUser = createTestUser(2L, OTHER_EMAIL);
        Item item = createTestItem(10L, otherUser);

        when(itemRepository.findById(10L))
            .thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getItemById(10L, EMAIL)
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );
    }

    // ==========================================
    // FILTER UND SORTIERUNG
    // ==========================================

    /** Prüft die Filterung und Sortierung der Items anhand der angegebenen Kriterien. */
    @Test
    void shouldReturnFilteredAndSortedItems() {

        User user = createTestUser(1L, EMAIL);
        Item item = createTestItem(10L, user);

        Sort sort = Sort.by(Sort.Direction.ASC, "name");

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(user));

        when(itemRepository.findFilteredItems(
            1L,
            Category.TOP,
            "Weiß",
            Season.SUMMER,
            Occasion.UNI,
            false,
            sort
        )).thenReturn(List.of(item));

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
            1L,
            Category.TOP,
            "Weiß",
            Season.SUMMER,
            Occasion.UNI,
            false,
            sort
        );
    }

    /** Prüft, dass ein ungültiges Sortierfeld abgelehnt wird. */
    @Test
    void shouldRejectInvalidSortField() {

        User user = createTestUser(1L, EMAIL);

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getFilteredItemsByUser(
                EMAIL,
                null,
                null,
                null,
                null,
                null,
                "invalidField",
                "ASC"
            )
        );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verify(itemRepository, never()).findFilteredItems(
            anyLong(), any(), any(), any(), any(), any(), any()
        );
    }

    /** Prüft, dass eine ungültige Sortierrichtung abgelehnt wird. */
    @Test
    void shouldRejectInvalidSortDirection() {

        User user = createTestUser(1L, EMAIL);

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.of(user));

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getFilteredItemsByUser(
                EMAIL,
                null,
                null,
                null,
                null,
                null,
                "name",
                "INVALID"
            )
        );

        assertEquals(
            HttpStatus.BAD_REQUEST,
            exception.getStatusCode()
        );

        verify(itemRepository, never()).findFilteredItems(
            anyLong(), any(), any(), any(), any(), any(), any()
        );
    }

    /** Prüft, dass die Filterung bei einem unbekannten Benutzer abgelehnt wird. */
    @Test
    void shouldRejectFilterWhenUserDoesNotExist() {

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> itemService.getFilteredItemsByUser(
                EMAIL,
                null,
                null,
                null,
                null,
                null,
                "name",
                "ASC"
            )
        );

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.getStatusCode()
        );

        verifyNoInteractions(itemRepository);
    }
}