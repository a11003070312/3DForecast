package com.example.lotterystats.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PredictionLayerDTO {
    private String number;
    private double prob;
    private int count;
    private String layer; // High, Mid, Low
    private double ratio;
}
