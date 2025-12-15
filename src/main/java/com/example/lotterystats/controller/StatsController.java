package com.example.lotterystats.controller;

import com.example.lotterystats.dto.PredictionLayerDTO;
import com.example.lotterystats.dto.RecordInputDTO;
import com.example.lotterystats.dto.UploadResponseDTO;
import com.example.lotterystats.entity.LotteryRecord;
import com.example.lotterystats.model.StatsResult;
import com.example.lotterystats.repository.LotteryRecordRepository;
import com.example.lotterystats.service.DataImportService;
import com.example.lotterystats.service.PredictionService;
import com.example.lotterystats.service.StatsAnalysisService;
import com.example.lotterystats.util.ExcelImportUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class StatsController {

    private final StatsAnalysisService statsService;
    private final PredictionService predictionService;
    private final DataImportService dataImportService;
    private final LotteryRecordRepository repository;

    @GetMapping("/")
    public String index(Model model) {
        StatsResult result = statsService.analyzeAll();
        model.addAttribute("stats", result);
        
        if (result.getAllPredictions() != null && !result.getAllPredictions().isEmpty()) {
            List<PredictionLayerDTO> layers = predictionService.layerPredictions(result.getAllPredictions());
            model.addAttribute("layers", layers);
        }
        
        return "index";
    }

    @PostMapping("/api/record")
    @ResponseBody
    public ResponseEntity<?> addRecord(@RequestBody RecordInputDTO input) {
        if (input.getPeriod() == null || input.getDrawDate() == null || input.getNumber() == null) {
            return ResponseEntity.badRequest().body("缺少必填字段");
        }
        if (!input.getNumber().matches("\\d{3}")) {
            return ResponseEntity.badRequest().body("号码必须是3位数字");
        }
        
        if (repository.findByPeriod(input.getPeriod()).isPresent()) {
             return ResponseEntity.badRequest().body("期号 " + input.getPeriod() + " 已存在");
        }

        LotteryRecord record = new LotteryRecord();
        record.setPeriod(input.getPeriod());
        record.setDrawDate(input.getDrawDate());
        record.setNumber(input.getNumber());
        record.setHundreds(input.getNumber().charAt(0) - '0');
        record.setTens(input.getNumber().charAt(1) - '0');
        record.setUnits(input.getNumber().charAt(2) - '0');
        
        repository.save(record);
        return ResponseEntity.ok().body("{\"message\": \"录入成功\"}");
    }

    @GetMapping("/api/history")
    @ResponseBody
    public Page<LotteryRecord> getHistory(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (keyword != null && !keyword.trim().isEmpty()) {
            return repository.findByPeriodContainingOrNumberContainingOrderByDrawDateDesc(keyword, keyword, pageable);
        }
        return repository.findAllByOrderByDrawDateDesc(pageable);
    }

    @GetMapping("/api/history/export")
    public ResponseEntity<byte[]> exportHistory(@RequestParam(required = false) String keyword) {
        try {
            List<LotteryRecord> records;
            if (keyword != null && !keyword.trim().isEmpty()) {
                records = repository.findByPeriodContainingOrNumberContainingOrderByDrawDateDesc(keyword, keyword);
            } else {
                records = repository.findAllByOrderByDrawDateAsc();
            }
            
            byte[] bytes = ExcelImportUtil.exportData(records);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=history_export.xlsx");
            return ResponseEntity.ok().headers(headers).body(bytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/upload")
    @ResponseBody
    public UploadResponseDTO upload(@RequestParam("file") MultipartFile file) {
        return dataImportService.importData(file);
    }

    @GetMapping("/template")
    @ResponseBody
    public ResponseEntity<byte[]> downloadTemplate() {
        try {
            byte[] bytes = ExcelImportUtil.buildTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=lottery_template.xlsx");
            return ResponseEntity.ok().headers(headers).body(bytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/format-excel")
    @ResponseBody
    public ResponseEntity<byte[]> formatExcel(@RequestParam("file") MultipartFile file) {
        try {
            byte[] bytes = ExcelImportUtil.standardizeExcel(file);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=lottery_formatted.xlsx");
            return ResponseEntity.ok().headers(headers).body(bytes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
