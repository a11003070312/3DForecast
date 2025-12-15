package com.example.lotterystats.controller;

import com.example.lotterystats.dto.PredictionLayerDTO;
import com.example.lotterystats.dto.UploadResponseDTO;
import com.example.lotterystats.model.StatsResult;
import com.example.lotterystats.service.DataImportService;
import com.example.lotterystats.service.PredictionService;
import com.example.lotterystats.service.StatsAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class StatsController {

    private final StatsAnalysisService statsService;
    private final PredictionService predictionService;
    private final DataImportService dataImportService;

    @GetMapping("/")
    public String index(Model model) {
        StatsResult result = statsService.analyzeAll();
        model.addAttribute("stats", result);
        
        if (result.getAllPredictions() != null && !result.getAllPredictions().isEmpty()) {
            List<PredictionLayerDTO> layers = predictionService.layerPredictions(result.getAllPredictions());
            // Just showing top K in layers or all?
            // Usually we show top K in the table.
            // Let's pass the top K layers or handle it in view.
            model.addAttribute("layers", layers);
        }
        
        return "index";
    }

    @PostMapping("/upload")
    @ResponseBody
    public UploadResponseDTO upload(@RequestParam("file") MultipartFile file) {
        return dataImportService.importData(file);
    }
}
