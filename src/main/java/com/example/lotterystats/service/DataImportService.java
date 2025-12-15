package com.example.lotterystats.service;

import com.example.lotterystats.dto.UploadResponseDTO;
import com.example.lotterystats.entity.LotteryRecord;
import com.example.lotterystats.repository.LotteryRecordRepository;
import com.example.lotterystats.util.ExcelImportUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataImportService {

    private final LotteryRecordRepository repository;

    @Transactional
    public UploadResponseDTO importData(MultipartFile file) {
        try {
            List<LotteryRecord> records = ExcelImportUtil.parseExcel(file);
            int total = records.size();
            int success = 0;
            int failure = 0;

            for (LotteryRecord record : records) {
                try {
                    if (repository.findByPeriod(record.getPeriod()).isPresent()) {
                        // Skip or Update? "period unique constraint" implies skip or fail.
                        // We will skip duplicates.
                        failure++;
                        continue;
                    }
                    repository.save(record);
                    success++;
                } catch (Exception e) {
                    failure++;
                    log.error("Failed to save record: {}", record, e);
                }
            }
            return new UploadResponseDTO(success, failure, "Import processed. Total parsed: " + total);
        } catch (IOException e) {
            log.error("Failed to parse Excel file", e);
            throw new RuntimeException("Failed to parse Excel file", e);
        }
    }
}
