package com.nutriscan.dto;

import java.time.LocalDate;

public class MealSummaryResponse {

    private LocalDate entryDate;
    private Integer dailyTarget;
    private Integer totalCalories;
    private boolean isExceeded;
    private Integer remainingCalories;

    public MealSummaryResponse() {
    }

    public MealSummaryResponse(LocalDate entryDate, Integer dailyTarget, Integer totalCalories, boolean isExceeded) {
        this.entryDate = entryDate;
        this.dailyTarget = dailyTarget;
        this.totalCalories = totalCalories;
        this.isExceeded = isExceeded;
        if (dailyTarget != null) {
            this.remainingCalories = dailyTarget - (totalCalories != null ? totalCalories : 0);
        }
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public Integer getDailyTarget() {
        return dailyTarget;
    }

    public void setDailyTarget(Integer dailyTarget) {
        this.dailyTarget = dailyTarget;
    }

    public Integer getTotalCalories() {
        return totalCalories;
    }

    public void setTotalCalories(Integer totalCalories) {
        this.totalCalories = totalCalories;
    }

    public boolean isExceeded() {
        return isExceeded;
    }

    public void setExceeded(boolean exceeded) {
        isExceeded = exceeded;
    }

    public Integer getRemainingCalories() {
        return remainingCalories;
    }

    public void setRemainingCalories(Integer remainingCalories) {
        this.remainingCalories = remainingCalories;
    }
}
