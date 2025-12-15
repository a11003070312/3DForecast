package com.example.lotterystats.service;

import com.example.lotterystats.config.StatsThresholdProperties;
import com.example.lotterystats.dto.PredictionDTO;
import com.example.lotterystats.dto.PredictionLayerDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private final StatsThresholdProperties threshold;

    public List<PredictionLayerDTO> layerPredictions(List<PredictionDTO> all) {
        double avgProb = 0.001; // 均匀概率
        return all.stream()
            .map(p -> {
                double ratio = p.getProb() / avgProb;
                String layer = ratio >= threshold.getHighRatio() ? "High" :
                               ratio >= threshold.getMidRatio() ? "Mid" : "Low";
                return new PredictionLayerDTO(p.getNumber(), p.getProb(), p.getCount(), layer, ratio);
            })
            .collect(Collectors.toList());
    }
}
