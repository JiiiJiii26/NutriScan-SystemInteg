package com.nutriscan.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MealEntryResponse {

    private Long id;
    private LocalDate entryDate;
    private String mealType;
    private String productName;
    private String barcode;
    private Double servings;
    private Integer caloriesPerServing;
    private Integer totalCalories;
    private LocalDateTime createdAt;

    public MealEntryResponse() {
    }

    public MealEntryResponse(Long id, LocalDate entryDate, String mealType, String productName,
                             String barcode, Double servings, Integer caloriesPerServing,
                             Integer totalCalories, LocalDateTime createdAt) {
        this.id = id;
        this.entryDate = entryDate;
        this.mealType = mealType;
        this.productName = productName;
        this.barcode = barcode;
        this.servings = servings;
        this.caloriesPerServing = caloriesPerServing;
        this.totalCalories = totalCalories;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getTotalCalories() {
        return totalCalories;
    }

    public void setTotalCalories(Integer totalCalories) {
        this.totalCalories = totalCalories;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
