package com.nutriscan.dto;

import java.time.LocalDateTime;

public class TargetResponse {

    private Long id;
    private Integer dailyCalories;
    private LocalDateTime updatedAt;

    public TargetResponse() {
    }

    public TargetResponse(Long id, Integer dailyCalories, LocalDateTime updatedAt) {
        this.id = id;
        this.dailyCalories = dailyCalories;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getDailyCalories() {
        return dailyCalories;
    }

    public void setDailyCalories(Integer dailyCalories) {
        this.dailyCalories = dailyCalories;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
