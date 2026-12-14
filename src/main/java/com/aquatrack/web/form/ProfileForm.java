package com.aquatrack.web.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProfileForm {

    @NotBlank(message = "Enter your name")
    @Size(max = 80, message = "Name is too long")
    private String name;

    @Min(value = 20, message = "Weight must be at least 20 kg")
    @Max(value = 300, message = "Weight must be at most 300 kg")
    private Integer weightKg;

    @NotNull(message = "Enter a daily goal")
    @Min(value = 500, message = "Goal must be at least 500 ml")
    @Max(value = 6000, message = "Goal must be at most 6000 ml")
    private Integer dailyGoalMl;

    @Min(value = 0, message = "Choose a reminder interval")
    @Max(value = 240, message = "Choose a reminder interval")
    private int reminderMinutes;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getWeightKg() { return weightKg; }
    public void setWeightKg(Integer weightKg) { this.weightKg = weightKg; }
    public Integer getDailyGoalMl() { return dailyGoalMl; }
    public void setDailyGoalMl(Integer dailyGoalMl) { this.dailyGoalMl = dailyGoalMl; }
    public int getReminderMinutes() { return reminderMinutes; }
    public void setReminderMinutes(int reminderMinutes) { this.reminderMinutes = reminderMinutes; }
}
