package com.example.backend.item;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Arrays;

/**
 * Service für das Hochladen und Entfernen von Artikelbildern.
 * Prüft Dateigröße und Bildformat, bevor das Bild beim Item gespeichert wird.
 */
@Service
public class ImageService {

    private static final long MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    /**
     * Prüft und speichert ein hochgeladenes Bild.
     * Akzeptiert JPEG, PNG und WebP mit einer maximalen Größe von 5 MB.
     */
    public void setImage(Item item, MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Die hochgeladene Bilddatei ist leer."
            );
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new ResponseStatusException(
                HttpStatus.CONTENT_TOO_LARGE,
                "Das Bild darf maximal 5 MB groß sein."
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
            !Arrays.asList(
                "image/jpeg",
                "image/png",
                "image/webp"
            ).contains(contentType.toLowerCase())) {

            throw new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Ungültiger Bildtyp. Erlaubt sind JPEG, PNG und WebP."
            );
        }

        try {

            byte[] imageBytes = file.getBytes();

            String detectedType = detectImageType(imageBytes);

            if (detectedType == null ||
                !detectedType.equals(contentType.toLowerCase())) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Der tatsächliche Dateiinhalt stimmt nicht mit dem angegebenen Bildtyp überein."
                );
            }

            item.setImage(imageBytes);
            item.setImageContentType(detectedType);

        } catch (IOException exception) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Das Bild konnte nicht gelesen werden.",
                exception
            );
        }
    }

    /**
     * Erkennt den tatsächlichen Bildtyp anhand der Dateisignatur.
     * Gibt den MIME-Type zurück oder null, wenn das Format nicht unterstützt wird.
     */
    private String detectImageType(byte[] bytes) {

        if (bytes.length >= 3 &&
            (bytes[0] & 0xFF) == 0xFF &&
            (bytes[1] & 0xFF) == 0xD8 &&
            (bytes[2] & 0xFF) == 0xFF) {

            return "image/jpeg";
        }

        if (bytes.length >= 8 &&
            (bytes[0] & 0xFF) == 0x89 &&
            bytes[1] == 0x50 &&
            bytes[2] == 0x4E &&
            bytes[3] == 0x47 &&
            bytes[4] == 0x0D &&
            bytes[5] == 0x0A &&
            bytes[6] == 0x1A &&
            bytes[7] == 0x0A) {

            return "image/png";
        }

        if (bytes.length >= 12 &&
            bytes[0] == 'R' &&
            bytes[1] == 'I' &&
            bytes[2] == 'F' &&
            bytes[3] == 'F' &&
            bytes[8] == 'W' &&
            bytes[9] == 'E' &&
            bytes[10] == 'B' &&
            bytes[11] == 'P') {

            return "image/webp";
        }

        return null;
    }

    /** Entfernt das Bild und den zugehörigen MIME-Type eines Artikels. */
    public void removeImage(Item item) {

        item.setImage(null);
        item.setImageContentType(null);
    }
}