package com.nutriscan.controller;

import com.nutriscan.dto.ProductResponse;
import com.nutriscan.exception.ExternalApiException;
import com.nutriscan.service.ProductLookupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

/**
 * Controller for product lookups via Open Food Facts API (Increment 3).
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final ProductLookupService productLookupService;

    public ProductController(ProductLookupService productLookupService) {
        this.productLookupService = productLookupService;
    }

    /**
     * GET /api/products/barcode/{barcode}
     * Retrieve nutrition facts by barcode.
     */
    @GetMapping("/barcode/{barcode}")
    public ResponseEntity<?> getProductByBarcode(@PathVariable("barcode") String barcode) {
        if (barcode == null || barcode.trim().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Barcode parameter cannot be empty", "status", 400));
        }

        return productLookupService.findByBarcode(barcode)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Product not found for barcode: " + barcode.trim(), "status", 404)));
    }

    /**
     * GET /api/products/search?name={query}
     * Search products by brand or product name.
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchProductsByName(@RequestParam(name = "name", required = false) String name) {
        if (name == null || name.trim().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Search query 'name' parameter is required", "status", 400));
        }

        List<ProductResponse> products = productLookupService.searchByName(name);
        return ResponseEntity.ok(products);
    }

    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<Map<String, Object>> handleExternalApiException(ExternalApiException ex) {
        HttpStatus status = ex.getStatus() != null ? ex.getStatus() : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status)
                .body(Map.of("error", ex.getMessage(), "status", status.value()));
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>> handleTimeoutException(ResourceAccessException ex) {
        log.error("External food database timeout: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(Map.of(
                        "error", "Food database is currently unavailable. Please try again later.",
                        "status", 504
                ));
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, Object>> handleRestClientException(RestClientException ex) {
        log.error("External food database communication failure: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of(
                        "error", "Food database is currently unavailable. Please try again later.",
                        "status", 503
                ));
    }
}
