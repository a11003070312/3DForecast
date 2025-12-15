package com.example.lotterystats.util;

import com.example.lotterystats.entity.LotteryRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ExcelImportUtil {

    public static List<LotteryRecord> parseExcel(MultipartFile file) throws IOException {
        List<LotteryRecord> records = new ArrayList<>();
        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Skip header

                // Assume format: Period | Date | Number
                // Adjust index based on actual requirement or robust detection
                // For now: 0: Period, 1: Date, 2: Number
                try {
                    String period = getCellValueAsString(row.getCell(0));
                    if (period == null || period.trim().isEmpty()) continue;

                    Cell dateCell = row.getCell(1);
                    LocalDate drawDate = null;
                    if (DateUtil.isCellDateFormatted(dateCell)) {
                        Date date = dateCell.getDateCellValue();
                        drawDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
                    } else {
                         // Try parsing string if needed, or assume it's valid date
                         // Simplification: skip if invalid
                         continue;
                    }

                    String number = getCellValueAsString(row.getCell(2));
                    if (number == null || number.length() != 3 || !number.matches("\\d{3}")) continue;

                    LotteryRecord record = new LotteryRecord();
                    record.setPeriod(period);
                    record.setDrawDate(drawDate);
                    record.setNumber(number);
                    
                    int n = Integer.parseInt(number);
                    record.setHundreds(n / 100);
                    record.setTens((n / 10) % 10);
                    record.setUnits(n % 10);

                    records.add(record);
                } catch (Exception e) {
                    // Log error for row?
                    // Continue to next row
                }
            }
        }
        return records;
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                // Handle integer stored as double
                double val = cell.getNumericCellValue();
                if (val == (long) val) {
                    return String.valueOf((long) val);
                }
                return String.valueOf(val);
            default:
                return "";
        }
    }
}
