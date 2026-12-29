package com.graduation.Kotaby.DTO;

public record RecitationStats(long attempts, double accuracy, double recentAccuracy) {

    public static double percentage(long correct, long total) {
        return total == 0 ? 0 : Math.round(correct * 1000.0 / total) / 10.0;
    }
}
