package com.nutriscan.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class MealEntryRequest {

    @NotNull(message = "Entry date is required")
    private LocalDate entryDate;

    @NotBlank(message = "Meal type is required")
    @Pattern(regexp = "(?i)^(BREAKFAST|LUNCH|DINNER|SNACK)$", message = "Meal type must be BREAKFAST, LUNCH, DINNER, or SNACK")
    private String mealType;

    @NotBlank(message = "Product name is required")
    @Size(min = 1, max = 255, message = "Product name must be between 1 and 255 characters")
    private String productName;

    @Size(max = 100, message = "Barcode must not exceed 100 characters")
    private String barcode;

    @NotNull(message = "Servings is required")
    @DecimalMin(value = "0.01", message = "Servings must be greater than zero")
    @DecimalMax(value = "100.0", message = "Servings cannot exceed 100")
    private Double servings;

    @NotNull(message = "Calories per serving is required")
    @Min(value = 0, message = "Calories per serving cannot be negative")
    @Max(value = 20000, message = "Calories per serving cannot exceed 20,000 kcal")
    private Integer caloriesPerServing;

    public MealEntryRequest() {
    }

    public MealEntryRequest(LocalDate entryDate, String mealType, String productName,
                            String barcode, Double servings, Integer caloriesPerServing) {
        this.entryDate = entryDate;
        this.mealType = mealType;
        this.productName = productName;
        this.barcode = barcode;
        this.servings = servings;
        this.caloriesPerServing = caloriesPerServing;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public Double getServings() {
        return servings;
    }

    public void setServings(Double servings) {
        this.servings = servings;
    }

    public Integer getCaloriesPerServing() {
        return caloriesPerServing;
    }

    public void setCaloriesPerServing(Integer caloriesPerServing) {
        this.caloriesPerServing = caloriesPerServing;
    }
}
