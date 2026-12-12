package com.graduation.Kotaby.DTO;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.Date;

public class StreakRequest {
    private Date date;
    @Min(value = 1, message = "Surah number must be between 1 and 114")
    @Max(value = 114, message = "Surah number must be between 1 and 114")
    private Integer lastSurah;
    @Min(value = 1, message = "Ayah number must be between 1 and 286")
    @Max(value = 286, message = "Ayah number must be between 1 and 286")
    private Integer lastAyah;

    public StreakRequest() {
    }

    public StreakRequest(Date date, Integer lastSurah, Integer lastAyah) {
        this.date = date;
        this.lastSurah = lastSurah;
        this.lastAyah = lastAyah;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public Integer getLastSurah() {
        return lastSurah;
    }

    public void setLastSurah(Integer lastSurah) {
        this.lastSurah = lastSurah;
    }

    public Integer getLastAyah() {
        return lastAyah;
    }

    public void setLastAyah(Integer lastAyah) {
        this.lastAyah = lastAyah;
    }
}
