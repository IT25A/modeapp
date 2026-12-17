
package com.example.backend.itemTest;

import com.example.backend.item.dto.ItemRequest;
import com.example.backend.item.dto.ItemResponse;
import com.example.backend.user.User;
import com.example.backend.user.UserRepository;
import com.example.backend.item.ItemRepository;
import com.example.backend.item.ItemService;
import com.example.backend.item.Item;
import com.example.backend.item.Category;
import com.example.backend.item.SubCategory;
import com.example.backend.item.Season;
import com.example.backend.item.Occasion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private User owner;

    @InjectMocks
    private ItemService itemService;

    private ItemRequest request;

    private final Long ownerId = 1L;

    private final BigDecimal price =
            new BigDecimal("29.99");

    private final LocalDate borrowedUntil =
            LocalDate.of(2026, 12, 31);

    private Category category;
    private SubCategory subCategory;
    private Season season;
    private Occasion occasion;

    @BeforeEach
    void setUp() {

        category = Category.values()[0];
        subCategory = SubCategory.values()[0];
        season = Season.values()[0];
        occasion = Occasion.values()[0];

        request = new ItemRequest(
                "T-Shirt",
                "Black",
                price,
                "Cotton T-Shirt",
                category,
                subCategory,
                season,
                occasion
        );

        lenient().when(owner.getId()).thenReturn(ownerId);
    }

    // ==========================================
    // CREATE ITEM
    // ==========================================

    @Test
    void createItem_success() {

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.of(owner));

        when(itemRepository.save(any(Item.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ItemResponse response =
                itemService.createItem(request, ownerId);

        ArgumentCaptor<Item> captor =
                ArgumentCaptor.forClass(Item.class);

        verify(itemRepository).save(captor.capture());

        Item saved = captor.getValue();

        // Entity überprüfen
        assertEquals("T-Shirt", saved.getName());
        assertEquals("Black", saved.getColor());
        assertEquals(price, saved.getPrice());
        assertEquals("Cotton T-Shirt", saved.getDescription());

        assertEquals(category, saved.getCategory());
        assertEquals(subCategory, saved.getSubCategory());
        assertEquals(season, saved.getSeason());
        assertEquals(occasion, saved.getOccasion());

        assertEquals(owner, saved.getOwner());
        assertFalse(saved.isBorrowed());
        assertNull(saved.getBorrowedUntil());

        // Response überprüfen
        assertNotNull(response);
        assertNull(response.id());
        assertEquals("T-Shirt", response.name());
        assertEquals("Black", response.color());
        assertEquals(price, response.price());
        assertEquals("Cotton T-Shirt", response.description());

        assertEquals(category, response.category());
        assertEquals(subCategory, response.subCategory());
        assertEquals(season, response.season());
        assertEquals(occasion, response.occasion());

        assertFalse(response.borrowed());
        assertNull(response.borrowedUntil());
        assertEquals(ownerId, response.ownerId());

        verify(userRepository).findById(ownerId);
        verify(itemRepository).save(any(Item.class));
    }

    @Test
    void createItem_ownerNotFound() {

        when(userRepository.findById(ownerId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> itemService.createItem(request, ownerId)
        );

        assertEquals("User not found", exception.getMessage());

        verify(userRepository).findById(ownerId);

        verify(itemRepository, never())
                .save(any(Item.class));
    }

    // ==========================================
    // UPDATE ITEM
    // ==========================================

    @Test
    void updateItem_success() {

        Long itemId = 1L;

        Item item = createTestItem();

        when(itemRepository.findById(itemId))
                .thenReturn(Optional.of(item));

        when(itemRepository.save(item))
                .thenReturn(item);

        ItemResponse response =
                itemService.updateItem(itemId, request);

        // Entity überprüfen
        assertEquals("T-Shirt", item.getName());
        assertEquals("Black", item.getColor());
        assertEquals(price, item.getPrice());
        assertEquals("Cotton T-Shirt", item.getDescription());

        assertEquals(category, item.getCategory());
        assertEquals(subCategory, item.getSubCategory());
        assertEquals(season, item.getSeason());
        assertEquals(occasion, item.getOccasion());

        // Bestehende Werte bleiben erhalten
        assertEquals(owner, item.getOwner());
        assertTrue(item.isBorrowed());
        assertEquals(borrowedUntil, item.getBorrowedUntil());

        // Response überprüfen
        assertNotNull(response);
        assertEquals("T-Shirt", response.name());
        assertEquals("Black", response.color());
        assertEquals(price, response.price());
        assertEquals("Cotton T-Shirt", response.description());

        assertEquals(category, response.category());
        assertEquals(subCategory, response.subCategory());
        assertEquals(season, response.season());
        assertEquals(occasion, response.occasion());

        assertTrue(response.borrowed());
        assertEquals(borrowedUntil, response.borrowedUntil());
        assertEquals(ownerId, response.ownerId());

        verify(itemRepository).findById(itemId);
        verify(itemRepository).save(item);
    }

    @Test
    void updateItem_itemNotFound() {

        Long itemId = 99L;

        when(itemRepository.findById(itemId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> itemService.updateItem(itemId, request)
        );

        assertEquals("Item not found", exception.getMessage());

        verify(itemRepository).findById(itemId);

        verify(itemRepository, never())
                .save(any(Item.class));
    }

    // ==========================================
    // DELETE ITEM
    // ==========================================

    @Test
    void deleteItem_success() {

        Long itemId = 1L;

        Item item = createTestItem();

        when(itemRepository.findById(itemId))
                .thenReturn(Optional.of(item));

        assertDoesNotThrow(
                () -> itemService.deleteItem(itemId)
        );

        verify(itemRepository).findById(itemId);
        verify(itemRepository).delete(item);
    }

    @Test
    void deleteItem_itemNotFound() {

        Long itemId = 99L;

        when(itemRepository.findById(itemId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> itemService.deleteItem(itemId)
        );

        assertEquals("Item not found", exception.getMessage());

        verify(itemRepository).findById(itemId);

        verify(itemRepository, never())
                .delete(any(Item.class));
    }

    // ==========================================
    // GET ITEMS BY USER
    // ==========================================

    @Test
    void getItemsByUser_success() {

        Item item1 = createTestItem();
        Item item2 = createTestItem();

        item1.setName("T-Shirt");
        item2.setName("Jeans");

        when(itemRepository.findByOwnerId(ownerId))
                .thenReturn(List.of(item1, item2));

        List<ItemResponse> responses =
                itemService.getItemsByUser(ownerId);

        assertNotNull(responses);
        assertEquals(2, responses.size());

        assertEquals("T-Shirt", responses.get(0).name());
        assertEquals("Jeans", responses.get(1).name());

        assertEquals(price, responses.get(0).price());
        assertEquals(category, responses.get(0).category());
        assertEquals(subCategory, responses.get(0).subCategory());
        assertEquals(season, responses.get(0).season());
        assertEquals(occasion, responses.get(0).occasion());

        assertEquals(ownerId, responses.get(0).ownerId());
        assertEquals(ownerId, responses.get(1).ownerId());

        verify(itemRepository).findByOwnerId(ownerId);
    }

    @Test
    void getItemsByUser_emptyList() {

        when(itemRepository.findByOwnerId(ownerId))
                .thenReturn(List.of());

        List<ItemResponse> responses =
                itemService.getItemsByUser(ownerId);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(itemRepository).findByOwnerId(ownerId);
    }

    // ==========================================
    // GET ITEM BY ID
    // ==========================================

    @Test
    void getItemById_success() {

        Long itemId = 1L;

        Item item = createTestItem();

        when(itemRepository.findById(itemId))
                .thenReturn(Optional.of(item));

        ItemResponse response =
                itemService.getItemById(itemId);

        assertNotNull(response);

        assertEquals("T-Shirt", response.name());
        assertEquals("Black", response.color());
        assertEquals(price, response.price());
        assertEquals("Cotton T-Shirt", response.description());

        assertEquals(category, response.category());
        assertEquals(subCategory, response.subCategory());
        assertEquals(season, response.season());
        assertEquals(occasion, response.occasion());

        assertTrue(response.borrowed());
        assertEquals(borrowedUntil, response.borrowedUntil());
        assertEquals(ownerId, response.ownerId());

        verify(itemRepository).findById(itemId);
    }

    @Test
    void getItemById_itemNotFound() {

        Long itemId = 99L;

        when(itemRepository.findById(itemId))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> itemService.getItemById(itemId)
        );

        assertEquals("Item not found", exception.getMessage());

        verify(itemRepository).findById(itemId);
    }

    // ==========================================
    // TEST HELPER
    // ==========================================

    private Item createTestItem() {

        Item item = new Item();

        item.setName("T-Shirt");
        item.setColor("Black");
        item.setPrice(price);
        item.setDescription("Cotton T-Shirt");

        item.setCategory(category);
        item.setSubCategory(subCategory);
        item.setSeason(season);
        item.setOccasion(occasion);

        item.setBorrowed(true);
        item.setBorrowedUntil(borrowedUntil);

        item.setOwner(owner);

        return item;
    }
}
