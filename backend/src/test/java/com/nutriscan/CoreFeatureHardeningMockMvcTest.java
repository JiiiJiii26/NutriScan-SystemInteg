package com.nutriscan;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nutriscan.dto.MealEntryRequest;
import com.nutriscan.dto.ProductResponse;
import com.nutriscan.dto.TargetRequest;
import com.nutriscan.exception.ExternalApiException;
import com.nutriscan.model.CalorieTarget;
import com.nutriscan.model.MealEntry;
import com.nutriscan.model.User;
import com.nutriscan.repository.CalorieTargetRepository;
import com.nutriscan.repository.MealEntryRepository;
import com.nutriscan.repository.UserRepository;
import com.nutriscan.service.ProductLookupService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Automated MockMvc and integration tests verifying Project Hardening:
 * - Core meal/target/profile functionality (200/201)
 * - Validation and global exception handling (400/404, no stack traces)
 * - Spring Security RBAC and ownership isolation (401/403)
 * - Cascade deletes and DTO safety
 * - Open Food Facts timeout/failure resilience (503/504)
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CoreFeatureHardeningMockMvcTest {

    @TestConfiguration
    static class TestProductLookupConfig {
        @Bean
        @Primary
        StubProductLookupService stubProductLookupService(RestTemplateBuilder builder, ObjectMapper objectMapper) {
            return new StubProductLookupService(builder, objectMapper);
        }
    }

    static class StubProductLookupService extends ProductLookupService {
        enum FailureMode { NONE, TIMEOUT, UNAVAILABLE }

        private FailureMode failureMode = FailureMode.NONE;

        StubProductLookupService(RestTemplateBuilder builder, ObjectMapper objectMapper) {
            super(builder, objectMapper);
        }

        void setFailureMode(FailureMode mode) {
            this.failureMode = mode;
        }

        @Override
        public Optional<ProductResponse> findByBarcode(String barcode) {
            if (failureMode == FailureMode.TIMEOUT) {
                throw new ResourceAccessException("Read timed out");
            }
            if (failureMode == FailureMode.UNAVAILABLE) {
                throw new ExternalApiException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Food database is currently unavailable. Please try again later."
                );
            }
            return Optional.of(new ProductResponse(barcode, "Test Snack", "1 pack", 150, ""));
        }

        @Override
        public List<ProductResponse> searchByName(String query) {
            if (failureMode == FailureMode.TIMEOUT) {
                throw new ResourceAccessException("Read timed out");
            }
            if (failureMode == FailureMode.UNAVAILABLE) {
                throw new ExternalApiException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Food database is currently unavailable. Please try again later."
                );
            }
            return List.of(new ProductResponse("123456", "Test Snack", "1 pack", 150, ""));
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MealEntryRepository mealEntryRepository;

    @Autowired
    private CalorieTargetRepository calorieTargetRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private StubProductLookupService stubProductLookupService;

    private User studentA;
    private User studentB;

    @BeforeEach
    void setUp() {
        stubProductLookupService.setFailureMode(StubProductLookupService.FailureMode.NONE);

        mealEntryRepository.deleteAll();
        calorieTargetRepository.deleteAll();
        userRepository.deleteAll();
        entityManager.flush();

        studentA = userRepository.save(new User(
                "Student One",
                "student1@univ.edu.ph",
                "$2a$10$dummyHashedPasswordValueForTest",
                "STUDENT",
                "LOCAL"
        ));
        studentB = userRepository.save(new User(
                "Student Two",
                "student2@univ.edu.ph",
                "$2a$10$dummyHashedPasswordValueForTest",
                "STUDENT",
                "LOCAL"
        ));
        entityManager.flush();
    }

    // =========================================================
    // Test 1: Valid requests (201 Created / 200 OK)
    // =========================================================

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "STUDENT")
    void testLogMeal_ValidRequest_Returns201() throws Exception {
        MealEntryRequest request = new MealEntryRequest(
                LocalDate.now(),
                "BREAKFAST",
                "Instant Pancit Canton",
                "4800016644810",
                1.5,
                260
        );

        mockMvc.perform(post("/api/meals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.mealType").value("BREAKFAST"))
                .andExpect(jsonPath("$.productName").value("Instant Pancit Canton"))
                .andExpect(jsonPath("$.totalCalories").value(390));
    }

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "STUDENT")
    void testGetMealsAndSummary_ValidRequest_Returns200() throws Exception {
        LocalDate today = LocalDate.now();
        calorieTargetRepository.save(new CalorieTarget(studentA, 500));
        mealEntryRepository.save(new MealEntry(studentA, today, "LUNCH", "Burger", null, 1.0, 600, 600));

        mockMvc.perform(get("/api/meals").param("date", today.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].productName").value("Burger"));

        mockMvc.perform(get("/api/meals/summary").param("date", today.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCalories").value(600))
                .andExpect(jsonPath("$.dailyTarget").value(500))
                .andExpect(jsonPath("$.exceeded").value(true));
    }

    // =========================================================
    // Test 2: Invalid requests (400 Bad Request, no stack trace)
    // =========================================================

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "STUDENT")
    void testLogMeal_InvalidRequest_NegativeServingsAndBlankName_Returns400() throws Exception {
        MealEntryRequest invalidRequest = new MealEntryRequest(
                LocalDate.now(),
                "SNACK",
                "",
                null,
                -1.0,
                150
        );

        mockMvc.perform(post("/api/meals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "STUDENT")
    void testSetTarget_OutOfBounds_Returns400() throws Exception {
        TargetRequest invalidTarget = new TargetRequest(200);

        mockMvc.perform(post("/api/target")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidTarget)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error", containsString("500")))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    // =========================================================
    // Test 3: Unauthenticated requests (401 Unauthorized)
    // =========================================================

    @Test
    void testCoreEndpoints_UnauthenticatedRequest_Returns401() throws Exception {
        mockMvc.perform(get("/api/meals"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").isNotEmpty());

        mockMvc.perform(get("/api/target"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    // =========================================================
    // Test 4: Unauthorized access (403 Forbidden / 404 Not Found)
    // =========================================================

    @Test
    @WithMockUser(username = "student2@univ.edu.ph", roles = "STUDENT")
    void testDeleteMeal_AnotherUsersMeal_Returns403() throws Exception {
        MealEntry studentAMeal = mealEntryRepository.save(
                new MealEntry(studentA, LocalDate.now(), "DINNER", "Adobo", null, 1.0, 450, 450)
        );
        entityManager.flush();

        mockMvc.perform(delete("/api/meals/{id}", studentAMeal.getId()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").isNotEmpty());

        assertTrue(mealEntryRepository.findById(studentAMeal.getId()).isPresent(),
                "Student A's meal must remain intact after unauthorized delete attempt");
    }

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "GUEST")
    void testMealsEndpoint_WrongRole_Returns403() throws Exception {
        mockMvc.perform(get("/api/meals"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "STUDENT")
    void testDeleteMeal_NonExistentId_Returns404() throws Exception {
        mockMvc.perform(delete("/api/meals/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Meal entry not found"));
    }

    // =========================================================
    // Test 5: External system failure (503 / 504 resilience)
    // =========================================================

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "STUDENT")
    void testProductLookupByBarcode_OpenFoodFactsTimeout_Returns504() throws Exception {
        stubProductLookupService.setFailureMode(StubProductLookupService.FailureMode.TIMEOUT);

        mockMvc.perform(get("/api/products/barcode/5449000000996"))
                .andExpect(status().isGatewayTimeout())
                .andExpect(jsonPath("$.status").value(504))
                .andExpect(jsonPath("$.error").value("Food database is currently unavailable. Please try again later."));
    }

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "STUDENT")
    void testProductSearchByName_OpenFoodFactsUnavailable_Returns503() throws Exception {
        stubProductLookupService.setFailureMode(StubProductLookupService.FailureMode.UNAVAILABLE);

        mockMvc.perform(get("/api/products/search").param("name", "pancit"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.error").value("Food database is currently unavailable. Please try again later."));
    }

    @Test
    void testProductLookupService_RealTimeout_Throws504ExternalApiException() {
        RestTemplateBuilder failingBuilder = new RestTemplateBuilder()
                .requestFactory(settings -> new org.springframework.http.client.SimpleClientHttpRequestFactory() {
                    @Override
                    public org.springframework.http.client.ClientHttpRequest createRequest(
                            java.net.URI uri, org.springframework.http.HttpMethod httpMethod) throws java.io.IOException {
                        throw new SocketTimeoutException("Read timed out");
                    }
                });
        ProductLookupService realService = new ProductLookupService(failingBuilder, objectMapper);

        ExternalApiException ex = assertThrows(ExternalApiException.class,
                () -> realService.findByBarcode("5449000000996"));

        assertEquals(HttpStatus.GATEWAY_TIMEOUT, ex.getStatus());
        assertEquals("Food database is currently unavailable. Please try again later.", ex.getMessage());
    }

    // =========================================================
    // Additional Hardening Checks: DTO Safety & Cascade Delete
    // =========================================================

    @Test
    @WithMockUser(username = "student1@univ.edu.ph", roles = "STUDENT")
    void testProfileAndMeEndpoints_NeverExposePasswordHash() throws Exception {
        mockMvc.perform(get("/api/profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("student1@univ.edu.ph"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("student1@univ.edu.ph"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void testCascadeDeleteUser_DeletesMealsAndTarget() {
        CalorieTarget target = calorieTargetRepository.save(new CalorieTarget(studentA, 1800));
        MealEntry meal = mealEntryRepository.save(
                new MealEntry(studentA, LocalDate.now(), "SNACK", "Crackers", "123456", 1.0, 120, 120)
        );
        entityManager.flush();
        Long studentAId = studentA.getId();
        entityManager.clear();

        User managedUser = userRepository.findById(studentAId).orElseThrow();
        userRepository.delete(managedUser);
        entityManager.flush();

        assertFalse(calorieTargetRepository.findById(target.getId()).isPresent(),
                "Calorie target should be cascade-deleted when user is deleted");
        assertFalse(mealEntryRepository.findById(meal.getId()).isPresent(),
                "Meal entries should be cascade-deleted when user is deleted");
    }
}
