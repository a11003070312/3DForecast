package com.example.lotterystats.model;

import com.example.lotterystats.dto.PredictionDTO;
import lombok.Data;

import java.util.List;

@Data
public class StatsResult {
    private int totalRecords;
    private List<PredictionDTO> topK;
    private List<PredictionDTO> allPredictions;
    private double chiSquareOrdered;
    private double chi2PValue;
    private int[][] positionFrequency; // [10][3]
    private double tripleRatio;
    private double pairRatio;
}
