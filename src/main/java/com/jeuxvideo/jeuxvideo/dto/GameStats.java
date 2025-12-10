package com.jeuxvideo.jeuxvideo.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class GameStats {
    long totalJeux;
    long totalTermines;
    long totalFavoris;
    double tempsJeuTotalHeures;
    double noteMoyenne;
}


