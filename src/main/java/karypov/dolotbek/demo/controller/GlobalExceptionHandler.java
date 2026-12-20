
package karypov.dolotbek.demo.controller;

import karypov.dolotbek.demo.exception.InsufficientStockException;
import karypov.dolotbek.demo.exception.ProductNotFoundException;
import karypov.dolotbek.demo.exception.PaymentFailedException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<Map<String, String>> notFound(
            ProductNotFoundException e) {

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler({
            InsufficientStockException.class,
            IllegalArgumentException.class,
            PaymentFailedException.class
    })
    public ResponseEntity<Map<String, String>> badRequest(
            RuntimeException e) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
    }
}
