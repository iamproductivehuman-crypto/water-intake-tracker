package com.aquatrack.service;

import java.time.LocalDate;

public record DaySummary(LocalDate date, int totalMl, int goalMl) {

    public int getPercent() {
        return goalMl == 0 ? 0 : (int) Math.round(totalMl * 100.0 / goalMl);
    }

    /** Percentage limited to 100, for drawing bars. */
    public int getBarPercent() {
        return Math.min(getPercent(), 100);
    }

    public boolean isGoalMet() {
        return totalMl >= goalMl;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getTotalMl() {
        return totalMl;
    }

    public int getGoalMl() {
        return goalMl;
    }
}
