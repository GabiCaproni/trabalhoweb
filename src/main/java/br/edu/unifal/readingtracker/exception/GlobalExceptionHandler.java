package br.edu.unifal.readingtracker.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> handleApiException(
            ApiException exception) {

        List<Map<String, String>> errors =
            exception.getErrors()
                .entrySet()
                .stream()
                .map(entry -> Map.of(
                    "field", entry.getKey(),
                    "message", entry.getValue()
                ))
                .toList();

        return ResponseEntity
            .status(exception.getStatus())
            .body(Map.of(
                "status", exception.getStatus(),
                "message", exception.getMessage(),
                "errors", errors
            ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidJson(
            HttpMessageNotReadableException exception) {

        return ResponseEntity.badRequest().body(Map.of(
            "status", 400,
            "message", "Invalid request body",
            "errors", List.of()
        ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidArgument(
            MethodArgumentTypeMismatchException exception) {

        return ResponseEntity.badRequest().body(Map.of(
            "status", 400,
            "message", "Invalid request parameter",
            "errors", List.of(Map.of(
                "field", exception.getName(),
                "message", "Invalid value"
            ))
        ));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(
            DataIntegrityViolationException exception) {

        return ResponseEntity.status(409).body(Map.of(
            "status", 409,
            "message", "Data integrity conflict",
            "errors", List.of()
        ));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            NoResourceFoundException exception) {

        return ResponseEntity.status(404).body(Map.of(
            "status", 404,
            "message", "Resource not found",
            "errors", List.of()
        ));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException exception) {

        return ResponseEntity.status(405).body(Map.of(
            "status", 405,
            "message", "Method not allowed",
            "errors", List.of()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleUnexpected(
            Exception exception) {

        exception.printStackTrace();

        return ResponseEntity.status(500).body(Map.of(
            "status", 500,
            "message", "Internal server error",
            "errors", List.of()
        ));
    }
}