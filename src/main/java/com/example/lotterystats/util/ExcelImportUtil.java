package com.example.lotterystats.util;

import com.example.lotterystats.entity.LotteryRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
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
                if (row.getRowNum() == 0) continue;
                try {
                    String period = getCellValueAsString(row.getCell(0));
                    if (period == null || period.trim().isEmpty()) continue;
                    String d1s = getCellValueAsString(row.getCell(1));
                    String d2s = getCellValueAsString(row.getCell(2));
                    String d3s = getCellValueAsString(row.getCell(3));
                    if (!isSingleDigit(d1s) || !isSingleDigit(d2s) || !isSingleDigit(d3s)) continue;
                    int d1 = Integer.parseInt(d1s);
                    int d2 = Integer.parseInt(d2s);
                    int d3 = Integer.parseInt(d3s);
                    String number = String.valueOf(d1) + d2 + d3;
                    LocalDate drawDate = resolveDrawDateFromPeriod(period);
                    LotteryRecord record = new LotteryRecord();
                    record.setPeriod(period);
                    record.setDrawDate(drawDate);
                    record.setNumber(number);
                    record.setHundreds(d1);
                    record.setTens(d2);
                    record.setUnits(d3);
                    records.add(record);
                } catch (Exception e) {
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

    private static boolean isSingleDigit(String s) {
        if (s == null) return false;
        return s.matches("^[0-9]$");
    }

    private static LocalDate resolveDrawDateFromPeriod(String period) {
        if (period != null && period.matches("^\\d{7}$")) {
            int year = Integer.parseInt(period.substring(0, 4));
            int day = Integer.parseInt(period.substring(4, 7));
            LocalDate base = LocalDate.of(year, 1, 1);
            return base.plusDays(day - 1);
        }
        return LocalDate.now(ZoneId.systemDefault());
    }

    public static byte[] exportData(List<LotteryRecord> records) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("历史数据");
            
            // Header Style
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setFont(headerFont);

            // Create Header
            Row header = sheet.createRow(0);
            String[] titles = {"期号", "开奖日期", "号码", "百位", "十位", "个位"};
            for (int i = 0; i < titles.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(titles[i]);
                cell.setCellStyle(headerStyle);
            }

            // Fill Data
            int rowNum = 1;
            for (LotteryRecord record : records) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(record.getPeriod());
                row.createCell(1).setCellValue(record.getDrawDate().toString());
                row.createCell(2).setCellValue(record.getNumber());
                row.createCell(3).setCellValue(record.getHundreds());
                row.createCell(4).setCellValue(record.getTens());
                row.createCell(5).setCellValue(record.getUnits());
            }

            // Auto-size columns
            for (int i = 0; i < titles.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        }
    }

    public static byte[] buildTemplate() throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet dict = wb.createSheet("字典");
            for (int i = 0; i <= 9; i++) {
                Row r = dict.createRow(i);
                Cell c = r.createCell(0);
                c.setCellValue(i);
            }
            wb.setSheetHidden(wb.getSheetIndex("字典"), true);
            Sheet sheet = wb.createSheet("数据录入");
            Font headerFont = wb.createFont();
            headerFont.setBold(true);
            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setFont(headerFont);
            CellStyle textCenter = wb.createCellStyle();
            textCenter.setAlignment(HorizontalAlignment.CENTER);
            textCenter.setVerticalAlignment(VerticalAlignment.CENTER);
            textCenter.setBorderTop(BorderStyle.THIN);
            textCenter.setBorderBottom(BorderStyle.THIN);
            textCenter.setBorderLeft(BorderStyle.THIN);
            textCenter.setBorderRight(BorderStyle.THIN);
            CellStyle numberStyle = wb.createCellStyle();
            numberStyle.cloneStyleFrom(textCenter);
            DataFormat df = wb.createDataFormat();
            numberStyle.setDataFormat(df.getFormat("0"));
            Row header = sheet.createRow(0);
            String[] titles = {"期号", "号码1", "号码2", "号码3"};
            for (int i = 0; i < titles.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(titles[i]);
                cell.setCellStyle(headerStyle);
            }
            sheet.setColumnWidth(0, 18 * 256);
            sheet.setColumnWidth(1, 10 * 256);
            sheet.setColumnWidth(2, 10 * 256);
            sheet.setColumnWidth(3, 10 * 256);
            sheet.createFreezePane(0, 1);
            DataValidationHelper helper = sheet.getDataValidationHelper();
            Name listName = wb.createName();
            listName.setNameName("digitList");
            listName.setRefersToFormula("'字典'!$A$1:$A$10");
            DataValidationConstraint listConstraint = helper.createFormulaListConstraint("digitList");
            CellRangeAddressList digitsRange = new CellRangeAddressList(1, 10000, 1, 3);
            DataValidation digitsValidation = helper.createValidation(listConstraint, digitsRange);
            digitsValidation.setShowErrorBox(true);
            sheet.addValidationData(digitsValidation);
            DataValidationConstraint periodConstraint = helper.createCustomConstraint("AND(LEN(A2)=7,ISNUMBER(VALUE(A2)),VALUE(LEFT(A2,4))>=2000,VALUE(RIGHT(A2,3))>=1,VALUE(RIGHT(A2,3))<=366)");
            CellRangeAddressList periodRange = new CellRangeAddressList(2, 10000, 0, 0);
            sheet.addValidationData(helper.createValidation(periodConstraint, periodRange));
            SheetConditionalFormatting scf = sheet.getSheetConditionalFormatting();
            ConditionalFormattingRule dupRule = scf.createConditionalFormattingRule("COUNTIF($A:$A,$A2)>1");
            PatternFormatting pf = dupRule.createPatternFormatting();
            pf.setFillBackgroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
            pf.setFillPattern(PatternFormatting.SOLID_FOREGROUND);
            scf.addConditionalFormatting(new CellRangeAddress[]{CellRangeAddress.valueOf("A2:A10000")}, dupRule);
            ConditionalFormattingRule outOfRange = scf.createConditionalFormattingRule("OR(B2<0,B2>9)");
            PatternFormatting pf2 = outOfRange.createPatternFormatting();
            pf2.setFillBackgroundColor(IndexedColors.ROSE.getIndex());
            pf2.setFillPattern(PatternFormatting.SOLID_FOREGROUND);
            scf.addConditionalFormatting(new CellRangeAddress[]{CellRangeAddress.valueOf("B2:D10000")}, outOfRange);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        }
    }

    public static byte[] standardizeExcel(MultipartFile file) throws IOException {
        try (InputStream is = file.getInputStream(); XSSFWorkbook wb = new XSSFWorkbook(is)) {
            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                wb.write(bos);
                return bos.toByteArray();
            }
            Row header = sheet.getRow(0);
            if (header == null) header = sheet.createRow(0);
            setCellString(header, 0, "期号");
            setCellString(header, 1, "号码1");
            setCellString(header, 2, "号码2");
            setCellString(header, 3, "号码3");
            Sheet dict = wb.getSheet("字典");
            if (dict == null) {
                dict = wb.createSheet("字典");
                for (int i = 0; i <= 9; i++) {
                    Row r = dict.createRow(i);
                    r.createCell(0).setCellValue(i);
                }
                wb.setSheetHidden(wb.getSheetIndex("字典"), true);
            }
            DataValidationHelper helper = sheet.getDataValidationHelper();
            Name listName = wb.getName("digitList");
            if (listName == null) {
                listName = wb.createName();
                listName.setNameName("digitList");
                listName.setRefersToFormula("'字典'!$A$1:$A$10");
            }
            DataValidationConstraint listConstraint = helper.createFormulaListConstraint("digitList");
            sheet.addValidationData(helper.createValidation(listConstraint, new CellRangeAddressList(1, 10000, 1, 3)));
            sheet.addValidationData(helper.createValidation(helper.createCustomConstraint("AND(LEN(A2)=7,ISNUMBER(VALUE(A2)),VALUE(LEFT(A2,4))>=2000,VALUE(RIGHT(A2,3))>=1,VALUE(RIGHT(A2,3))<=366)"), new CellRangeAddressList(2, 10000, 0, 0)));
            SheetConditionalFormatting scf = sheet.getSheetConditionalFormatting();
            scf.addConditionalFormatting(new CellRangeAddress[]{CellRangeAddress.valueOf("A2:A10000")}, scf.createConditionalFormattingRule("COUNTIF($A:$A,$A2)>1"));
            scf.addConditionalFormatting(new CellRangeAddress[]{CellRangeAddress.valueOf("B2:D10000")}, scf.createConditionalFormattingRule("OR(B2<0,B2>9)"));
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            return bos.toByteArray();
        }
    }

    private static void setCellString(Row row, int idx, String val) {
        Cell c = row.getCell(idx);
        if (c == null) c = row.createCell(idx);
        c.setCellValue(val);
    }
}
