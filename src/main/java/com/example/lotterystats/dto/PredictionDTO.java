package com.example.lotterystats.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PredictionDTO {
    private String number;
    private double prob;
    private int count;
}
