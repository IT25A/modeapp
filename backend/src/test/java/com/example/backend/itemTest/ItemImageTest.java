package com.example.backend.itemTest;

import com.example.backend.item.ImageService;
import com.example.backend.item.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class ImageServiceTest {

    private ImageService imageService;
    private Item item;

    private static final byte[] JPEG = {
        (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x01, 0x02
    };

    private static final byte[] PNG = {
        (byte) 0x89, 0x50, 0x4E, 0x47,
        0x0D, 0x0A, 0x1A, 0x0A, 0x01
    };

    private static final byte[] WEBP = {
        'R', 'I', 'F', 'F', 0x00, 0x00, 0x00, 0x00,
        'W', 'E', 'B', 'P', 0x01
    };

    @BeforeEach
    void setUp() {
        imageService = new ImageService();
        item = new Item();
    }

    @Test
    void shouldStoreValidJpegImage() {
        MockMultipartFile file = file("photo.jpg", "image/jpeg", JPEG);

        imageService.setImage(item, file);

        assertArrayEquals(JPEG, item.getImage());
        assertEquals("image/jpeg", item.getImageContentType());
    }

    @Test
    void shouldStoreValidPngImage() {
        MockMultipartFile file = file("photo.png", "image/png", PNG);

        imageService.setImage(item, file);

        assertArrayEquals(PNG, item.getImage());
        assertEquals("image/png", item.getImageContentType());
    }

    @Test
    void shouldStoreValidWebpImage() {
        MockMultipartFile file = file("photo.webp", "image/webp", WEBP);

        imageService.setImage(item, file);

        assertArrayEquals(WEBP, item.getImage());
        assertEquals("image/webp", item.getImageContentType());
    }

    @Test
    void shouldRejectNullImage() {
        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> imageService.setImage(item, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void shouldRejectEmptyImage() {
        MockMultipartFile file = file("empty.jpg", "image/jpeg", new byte[0]);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> imageService.setImage(item, file)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void shouldRejectUnsupportedContentType() {
        MockMultipartFile file = file("photo.gif", "image/gif", JPEG);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> imageService.setImage(item, file)
        );

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, exception.getStatusCode());
    }

    @Test
    void shouldRejectContentTypeThatDoesNotMatchFileContent() {
        MockMultipartFile file = file("photo.png", "image/png", JPEG);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> imageService.setImage(item, file)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void shouldRejectInvalidImageBytes() {
        MockMultipartFile file = file(
            "photo.jpg", "image/jpeg", new byte[] {1, 2, 3, 4}
        );

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> imageService.setImage(item, file)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void shouldRejectImageLargerThanFiveMegabytes() {
        byte[] oversized = new byte[5 * 1024 * 1024 + 1];
        MockMultipartFile file = file("large.jpg", "image/jpeg", oversized);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> imageService.setImage(item, file)
        );

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, exception.getStatusCode());
    }

    @Test
    void shouldRemoveImageAndContentType() {
        item.setImage(JPEG.clone());
        item.setImageContentType("image/jpeg");

        imageService.removeImage(item);

        assertNull(item.getImage());
        assertNull(item.getImageContentType());
    }

    private MockMultipartFile file(String filename, String contentType, byte[] bytes) {
        return new MockMultipartFile("image", filename, contentType, bytes);
    }
}