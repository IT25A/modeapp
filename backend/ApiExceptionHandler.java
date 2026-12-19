package com.example.backend;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    private ResponseEntity<Map<String, Object>> error(
            HttpStatus status,
            String message) {

        return ResponseEntity.status(status).body(Map.of(
            "timestamp", LocalDateTime.now().toString(),
            "status", status.value(),
            "error", status.getReasonPhrase(),
            "message", message
        ));
    }

    // Fehler bei der Validierung von Formularfeldern
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Map<String, Object>> handleBindException(
            BindException exception) {

        String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(field -> field.getField() + ": " +
                          field.getDefaultMessage())
            .collect(Collectors.joining("; "));

        return error(
            HttpStatus.BAD_REQUEST,
            message.isBlank() ? "Ungültige Eingabedaten." : message
        );
    }

    // Fehler bei der Validierung von JSON-Anfragen
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(field -> field.getField() + ": " +
                          field.getDefaultMessage())
            .collect(Collectors.joining("; "));

        return error(HttpStatus.BAD_REQUEST, message);
    }

    // Datei ist größer als erlaubt
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> handleMaxUploadSize(
            MaxUploadSizeExceededException exception) {

        return error(
            HttpStatus.PAYLOAD_TOO_LARGE,
            "Der Upload ist zu groß. Die maximale Bildgröße beträgt 5 MB."
        );
    }

    // Eigene ResponseStatusExceptions
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatus(
            ResponseStatusException exception) {

        HttpStatus status = HttpStatus.valueOf(
            exception.getStatusCode().value()
        );

        return error(
            status,
            exception.getReason() != null
                ? exception.getReason()
                : "Die Anfrage konnte nicht verarbeitet werden."
        );
    }
}
