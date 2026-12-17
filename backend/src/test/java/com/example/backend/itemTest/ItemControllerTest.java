

package com.example.backend.itemTest;

import com.example.backend.item.dto.ItemRequest;
import com.example.backend.item.dto.ItemResponse;
import com.example.backend.item.ItemService;
import com.example.backend.item.Category;
import com.example.backend.item.SubCategory;
import com.example.backend.item.Season;
import com.example.backend.item.Occasion;
import com.example.backend.item.ItemController;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemControllerTest {

    @Mock
    private ItemService itemService;

    @InjectMocks
    private ItemController itemController;

    private ItemRequest request;
    private ItemResponse response;

    private final Long itemId = 1L;
    private final Long ownerId = 2L;

    @BeforeEach
    void setUp() {
        request = new ItemRequest(
                "T-Shirt",
                "Black",
                new BigDecimal("29.99"),
                "Cotton T-Shirt",
                Category.values()[0],
                SubCategory.values()[0],
                Season.values()[0],
                Occasion.values()[0]
        );

        response = new ItemResponse(
                itemId,
                "T-Shirt",
                "Black",
                new BigDecimal("29.99"),
                "Cotton T-Shirt",
                Category.values()[0],
                SubCategory.values()[0],
                Season.values()[0],
                Occasion.values()[0],
                false,
                null,
                ownerId
        );
    }

    // UPDATE

    @Test
    void updateItem_success() {
        when(itemService.updateItem(itemId, request))
                .thenReturn(response);

        ItemResponse result =
                itemController.updateItem(itemId, request);

        assertNotNull(result);
        assertEquals(response, result);

        verify(itemService).updateItem(itemId, request);
    }

    // GET ITEMS BY USER

    @Test
    void getItemsByUser_success() {
        List<ItemResponse> items = List.of(response);

        when(itemService.getItemsByUser(ownerId))
                .thenReturn(items);

        List<ItemResponse> result =
                itemController.getItemsByUser(ownerId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(response, result.get(0));

        verify(itemService).getItemsByUser(ownerId);
    }

    @Test
    void getItemsByUser_emptyList() {
        when(itemService.getItemsByUser(ownerId))
                .thenReturn(List.of());

        List<ItemResponse> result =
                itemController.getItemsByUser(ownerId);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(itemService).getItemsByUser(ownerId);
    }

    // GET ITEM BY ID

    @Test
    void getItemById_success() {
        when(itemService.getItemById(itemId))
                .thenReturn(response);

        ItemResponse result =
                itemController.getItemById(itemId);

        assertNotNull(result);
        assertEquals(response, result);

        verify(itemService).getItemById(itemId);
    }

    // CREATE

    @Test
    void createItem_success() {
        when(itemService.createItem(request, ownerId))
                .thenReturn(response);

        ItemResponse result =
                itemController.createItem(request, ownerId);

        assertNotNull(result);
        assertEquals(response, result);

        verify(itemService).createItem(request, ownerId);
    }

    // DELETE

    @Test
    void deleteItem_success() {
        doNothing().when(itemService).deleteItem(itemId);

        assertDoesNotThrow(
                () -> itemController.deleteItem(itemId)
        );

        verify(itemService).deleteItem(itemId);
    }
}
