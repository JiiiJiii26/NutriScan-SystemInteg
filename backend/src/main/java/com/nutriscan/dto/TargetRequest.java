package com.nutriscan.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class TargetRequest {

    @NotNull(message = "Daily calories target is required")
    @Min(value = 500, message = "Daily calorie target must be at least 500 kcal")
    @Max(value = 10000, message = "Daily calorie target cannot exceed 10,000 kcal")
    private Integer dailyCalories;

    public TargetRequest() {
    }

    public TargetRequest(Integer dailyCalories) {
        this.dailyCalories = dailyCalories;
    }

    public Integer getDailyCalories() {
        return dailyCalories;
    }

    public void setDailyCalories(Integer dailyCalories) {
        this.dailyCalories = dailyCalories;
    }
}
