package com.nutriscan.controller;

import com.nutriscan.dto.ProductResponse;
import com.nutriscan.service.ProductLookupService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller for product lookups via Open Food Facts API (Increment 3).
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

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
            return ResponseEntity.badRequest().body(Map.of("error", "Barcode parameter cannot be empty"));
        }

        return productLookupService.findByBarcode(barcode)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body((ProductResponse) null));
    }

    /**
     * GET /api/products/search?name={query}
     * Search products by brand or product name.
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchProductsByName(@RequestParam(name = "name", required = false) String name) {
        if (name == null || name.trim().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Search query 'name' parameter is required"));
        }

        List<ProductResponse> products = productLookupService.searchByName(name);
        return ResponseEntity.ok(products);
    }
}
