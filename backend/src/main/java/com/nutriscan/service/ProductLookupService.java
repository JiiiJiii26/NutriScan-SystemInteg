package com.nutriscan.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nutriscan.dto.ProductResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service that connects to Open Food Facts API to retrieve product and nutritional data.
 */
@Service
public class ProductLookupService {

    private static final Logger log = LoggerFactory.getLogger(ProductLookupService.class);
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public ProductLookupService(RestTemplateBuilder restTemplateBuilder, ObjectMapper objectMapper) {
        // Enforce 5-second connection and read timeout as requested
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = objectMapper;
    }

    /**
     * Helper to attach polite User-Agent for Open Food Facts API terms of use.
     */
    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", "NutriScan - Android/Web Student Diet App - contact@nutriscan.local");
        return headers;
    }

    /**
     * Lookup a product by its barcode from Open Food Facts API v2.
     */
    public Optional<ProductResponse> findByBarcode(String barcode) {
        if (barcode == null || barcode.trim().isBlank()) {
            return Optional.empty();
        }

        String sanitizedBarcode = barcode.trim();
        String url = "https://world.openfoodfacts.org/api/v2/product/" + sanitizedBarcode + ".json";

        try {
            HttpEntity<Void> entity = new HttpEntity<>(getHeaders());
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                int status = root.path("status").asInt(0);
                if (status == 1 && root.hasNonNull("product")) {
                    JsonNode product = root.path("product");
                    ProductResponse productResponse = parseProductNode(sanitizedBarcode, product);
                    return Optional.of(productResponse);
                }
            }
        } catch (ResourceAccessException e) {
            log.warn("Timeout or connection error accessing Open Food Facts for barcode {}: {}", sanitizedBarcode, e.getMessage());
        } catch (Exception e) {
            log.warn("Error parsing Open Food Facts response for barcode {}: {}", sanitizedBarcode, e.getMessage());
        }

        return Optional.empty();
    }

    /**
     * Search products by text/name query from Open Food Facts API.
     */
    public List<ProductResponse> searchByName(String query) {
        List<ProductResponse> results = new ArrayList<>();
        if (query == null || query.trim().isBlank()) {
            return results;
        }

        String sanitizedQuery = query.trim();
        String url = "https://world.openfoodfacts.org/cgi/search.pl?search_terms="
                + sanitizedQuery + "&search_simple=1&action=process&json=1&page_size=5";

        try {
            HttpEntity<Void> entity = new HttpEntity<>(getHeaders());
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode products = root.path("products");
                if (products.isArray()) {
                    for (JsonNode productNode : products) {
                        String code = productNode.path("code").asText("");
                        ProductResponse p = parseProductNode(code, productNode);
                        // Filter out empty names
                        if (!p.getProductName().equals("Unknown Product")) {
                            results.add(p);
                        }
                    }
                }
            }
        } catch (ResourceAccessException e) {
            log.warn("Timeout searching Open Food Facts for '{}': {}", sanitizedQuery, e.getMessage());
        } catch (Exception e) {
            log.warn("Error searching Open Food Facts for '{}': {}", sanitizedQuery, e.getMessage());
        }

        return results;
    }

    /**
     * Safely parse Open Food Facts product JSON node into a clean ProductResponse DTO.
     */
    private ProductResponse parseProductNode(String barcode, JsonNode productNode) {
        // 1. Product Name
        String name = productNode.path("product_name").asText("");
        if (name.isBlank()) {
            name = productNode.path("product_name_en").asText("");
        }
        if (name.isBlank()) {
            name = productNode.path("generic_name").asText("");
        }
        if (name.isBlank()) {
            name = "Unknown Product";
        }

        // 2. Serving Size
        String servingSize = productNode.path("serving_size").asText("1 serving");
        if (servingSize.isBlank()) {
            servingSize = "1 serving";
        }

        // 3. Calories (energy-kcal)
        JsonNode nutriments = productNode.path("nutriments");
        int calories = 0;
        if (nutriments.hasNonNull("energy-kcal_serving")) {
            calories = (int) Math.round(nutriments.path("energy-kcal_serving").asDouble(0));
        } else if (nutriments.hasNonNull("energy-kcal_100g")) {
            calories = (int) Math.round(nutriments.path("energy-kcal_100g").asDouble(0));
        } else if (nutriments.hasNonNull("energy-kcal_value")) {
            calories = (int) Math.round(nutriments.path("energy-kcal_value").asDouble(0));
        } else if (nutriments.hasNonNull("energy_serving")) {
            // Energy in kJ converted to kcal (1 kcal = 4.184 kJ)
            double kj = nutriments.path("energy_serving").asDouble(0);
            calories = (int) Math.round(kj / 4.184);
        } else if (nutriments.hasNonNull("energy_100g")) {
            double kj = nutriments.path("energy_100g").asDouble(0);
            calories = (int) Math.round(kj / 4.184);
        }

        // 4. Image URL
        String imageUrl = productNode.path("image_front_url").asText("");
        if (imageUrl.isBlank()) {
            imageUrl = productNode.path("image_url").asText("");
        }
        if (imageUrl.isBlank()) {
            imageUrl = productNode.path("image_small_url").asText("");
        }

        return new ProductResponse(barcode, name, servingSize, calories, imageUrl);
    }
}
