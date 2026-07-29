package ai.tcgen;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Exports AI-generated test cases to:
 *  1. JSON  → test_cases/{screenName}_{timestamp}.json
 *  2. Excel → test_cases/{screenName}_{timestamp}.xlsx
 *
 * Output directory is created automatically under the project root.
 * Both formats are generated in a single exportAll() call.
 */
public class TestCaseExporter {

    private static final Logger log = LogManager.getLogger(TestCaseExporter.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String OUTPUT_DIR = "test_cases";

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Exports test cases to both JSON and Excel.
     * Returns the output directory path.
     */
    public static String exportAll(List<TestCase> testCases, String screenName) {
        String timestamp  = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String safeName   = screenName.replaceAll("[^a-zA-Z0-9]", "_");
        String baseName   = safeName + "_" + timestamp;
        String outputDir  = ensureOutputDir();

        String jsonPath  = outputDir + File.separator + baseName + ".json";
        String excelPath = outputDir + File.separator + baseName + ".xlsx";

        exportJson(testCases, jsonPath);
        exportExcel(testCases, screenName, excelPath);

        log.info("[TCExporter] Exported {} test cases for '{}'", testCases.size(), screenName);
        log.info("[TCExporter] JSON  → {}", jsonPath);
        log.info("[TCExporter] Excel → {}", excelPath);

        return outputDir;
    }

    // ── JSON Export ───────────────────────────────────────────────────────────

    private static void exportJson(List<TestCase> testCases, String path) {
        try {
            ArrayNode root = MAPPER.createArrayNode();
            for (TestCase tc : testCases) {
                ObjectNode node = MAPPER.createObjectNode();
                node.put("id",           tc.getId());
                node.put("title",        tc.getTitle());
                node.put("screen",       tc.getScreenName());
                node.put("category",     tc.getCategory());
                node.put("priority",     tc.getPriority());
                node.put("precondition", tc.getPrecondition());
                node.put("expected",     tc.getExpected());
                node.put("element",      tc.getElement());

                ArrayNode steps = node.putArray("steps");
                if (tc.getSteps() != null) {
                    tc.getSteps().forEach(steps::add);
                }
                root.add(node);
            }
            MAPPER.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(path), root);
        } catch (Exception e) {
            log.error("[TCExporter] JSON export failed: {}", e.getMessage());
        }
    }

    // ── Excel Export ──────────────────────────────────────────────────────────

    private static void exportExcel(List<TestCase> testCases,
                                    String screenName,
                                    String path) {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {

            // ── Summary Sheet ──────────────────────────────────────────────
            XSSFSheet summary = wb.createSheet("Summary");
            buildSummarySheet(wb, summary, testCases, screenName);

            // ── Test Cases Sheet ───────────────────────────────────────────
            XSSFSheet tcSheet = wb.createSheet("Test Cases");
            buildTestCasesSheet(wb, tcSheet, testCases);

            // ── Per-Category Sheets ────────────────────────────────────────
            Map<String, List<TestCase>> byCategory = testCases.stream()
                    .collect(Collectors.groupingBy(TestCase::getCategory));

            for (Map.Entry<String, List<TestCase>> entry : byCategory.entrySet()) {
                XSSFSheet catSheet = wb.createSheet(entry.getKey());
                buildTestCasesSheet(wb, catSheet, entry.getValue());
            }

            try (FileOutputStream fos = new FileOutputStream(path)) {
                wb.write(fos);
            }

        } catch (Exception e) {
            log.error("[TCExporter] Excel export failed: {}", e.getMessage());
        }
    }

    private static void buildSummarySheet(XSSFWorkbook wb,
                                          XSSFSheet sheet,
                                          List<TestCase> testCases,
                                          String screenName) {
        CellStyle titleStyle   = createStyle(wb, true, 14, "4472C4", "FFFFFF");
        CellStyle headerStyle  = createStyle(wb, true, 11, "D9E1F2", "000000");
        CellStyle valueStyle   = createStyle(wb, false, 11, "FFFFFF", "000000");
        CellStyle highStyle    = createStyle(wb, true, 10, "FF0000", "FFFFFF");
        CellStyle medStyle     = createStyle(wb, true, 10, "FFC000", "000000");
        CellStyle lowStyle     = createStyle(wb, true, 10, "92D050", "000000");

        int row = 0;
        Row titleRow = sheet.createRow(row++);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("AI Generated Test Cases — " + screenName);
        titleCell.setCellStyle(titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));
        sheet.createRow(row++);
        addSummaryRow(sheet, row++, headerStyle, valueStyle,
                "Generated On", new SimpleDateFormat("dd-MMM-yyyy HH:mm").format(new Date()));
        addSummaryRow(sheet, row++, headerStyle, valueStyle,
                "Screen", screenName);
        addSummaryRow(sheet, row++, headerStyle, valueStyle,
                "Total Test Cases", String.valueOf(testCases.size()));

        sheet.createRow(row++);
        Row catHeader = sheet.createRow(row++);
        createCell(catHeader, 0, "Category", headerStyle);
        createCell(catHeader, 1, "Count", headerStyle);
        createCell(catHeader, 2, "Priority Breakdown", headerStyle);

        Map<String, List<TestCase>> byCategory = testCases.stream()
                .collect(Collectors.groupingBy(TestCase::getCategory));

        String[] categories = {"POSITIVE", "NEGATIVE", "EDGE_CASE", "ACCESSIBILITY"};
        for (String cat : categories) {
            List<TestCase> catTcs = byCategory.getOrDefault(cat, List.of());
            long high = catTcs.stream().filter(t -> "HIGH".equals(t.getPriority())).count();
            long med  = catTcs.stream().filter(t -> "MEDIUM".equals(t.getPriority())).count();
            long low  = catTcs.stream().filter(t -> "LOW".equals(t.getPriority())).count();

            Row catRow = sheet.createRow(row++);
            createCell(catRow, 0, cat, valueStyle);
            createCell(catRow, 1, String.valueOf(catTcs.size()), valueStyle);
            createCell(catRow, 2,
                    "HIGH: " + high + "  MED: " + med + "  LOW: " + low,
                    valueStyle);
        }

        // Blank row
        sheet.createRow(row++);

        // Priority breakdown
        Row priHeader = sheet.createRow(row++);
        createCell(priHeader, 0, "Priority", headerStyle);
        createCell(priHeader, 1, "Count", headerStyle);

        long high = testCases.stream().filter(t -> "HIGH".equals(t.getPriority())).count();
        long med  = testCases.stream().filter(t -> "MEDIUM".equals(t.getPriority())).count();
        long low  = testCases.stream().filter(t -> "LOW".equals(t.getPriority())).count();

        addPriorityRow(sheet, row++, highStyle, valueStyle, "HIGH", high);
        addPriorityRow(sheet, row++, medStyle,  valueStyle, "MEDIUM", med);
        addPriorityRow(sheet, row,   lowStyle,  valueStyle, "LOW", low);

        // Column widths
        sheet.setColumnWidth(0, 5000);
        sheet.setColumnWidth(1, 3000);
        sheet.setColumnWidth(2, 8000);
        sheet.setColumnWidth(3, 5000);
    }

    private static void buildTestCasesSheet(XSSFWorkbook wb,
                                            XSSFSheet sheet,
                                            List<TestCase> testCases) {
        CellStyle headerStyle = createStyle(wb, true, 11, "4472C4", "FFFFFF");
        CellStyle highStyle   = createStyle(wb, false, 10, "FFE0E0", "000000");
        CellStyle medStyle    = createStyle(wb, false, 10, "FFF3CD", "000000");
        CellStyle lowStyle    = createStyle(wb, false, 10, "E2EFDA", "000000");
        CellStyle defStyle    = createStyle(wb, false, 10, "FFFFFF", "000000");

        // Header row
        String[] headers = {"ID", "Title", "Category", "Priority",
                "Precondition", "Steps", "Expected Result", "Target Element"};
        Row header = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            createCell(header, i, headers[i], headerStyle);
        }

        // Data rows
        int rowNum = 1;
        for (TestCase tc : testCases) {
            Row row = sheet.createRow(rowNum++);

            CellStyle rowStyle = defStyle;
            switch (tc.getPriority()) {
                case "HIGH":   rowStyle = highStyle; break;
                case "MEDIUM": rowStyle = medStyle;  break;
                case "LOW":    rowStyle = lowStyle;  break;
            }

            String stepsText = tc.getSteps() == null ? "" :
                    tc.getSteps().stream()
                            .map(s -> (tc.getSteps().indexOf(s) + 1) + ". " + s)
                            .collect(Collectors.joining("\n"));

            createCell(row, 0, tc.getId(),           rowStyle);
            createCell(row, 1, tc.getTitle(),         rowStyle);
            createCell(row, 2, tc.getCategory(),      rowStyle);
            createCell(row, 3, tc.getPriority(),      rowStyle);
            createCell(row, 4, tc.getPrecondition(),  rowStyle);
            createCell(row, 5, stepsText,             rowStyle);
            createCell(row, 6, tc.getExpected(),      rowStyle);
            createCell(row, 7, tc.getElement(),       rowStyle);

            // Auto height for multi-line steps
            row.setHeight((short) -1);
        }

        // Column widths
        sheet.setColumnWidth(0, 2500);
        sheet.setColumnWidth(1, 10000);
        sheet.setColumnWidth(2, 4000);
        sheet.setColumnWidth(3, 3500);
        sheet.setColumnWidth(4, 7000);
        sheet.setColumnWidth(5, 12000);
        sheet.setColumnWidth(6, 9000);
        sheet.setColumnWidth(7, 6000);

        // Freeze header
        sheet.createFreezePane(0, 1);

        // Auto filter
        sheet.setAutoFilter(new CellRangeAddress(0, 0, 0, headers.length - 1));
    }

    // ── Style / Cell Helpers ──────────────────────────────────────────────────

    private static CellStyle createStyle(XSSFWorkbook wb, boolean bold,
                                         int fontSize, String bgHex, String fgHex) {
        XSSFCellStyle style = wb.createCellStyle();
        XSSFFont font = wb.createFont();
        font.setBold(bold);
        font.setFontHeightInPoints((short) fontSize);
        font.setColor(new XSSFColor(hexToBytes(fgHex), null));
        style.setFont(font);

        if (!bgHex.equals("FFFFFF")) {
            style.setFillForegroundColor(new XSSFColor(hexToBytes(bgHex), null));
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        }

        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setWrapText(true);
        style.setVerticalAlignment(VerticalAlignment.TOP);
        return style;
    }

    private static byte[] hexToBytes(String hex) {
        return new byte[]{
                (byte) Integer.parseInt(hex.substring(0, 2), 16),
                (byte) Integer.parseInt(hex.substring(2, 4), 16),
                (byte) Integer.parseInt(hex.substring(4, 6), 16)
        };
    }

    private static void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private static void addSummaryRow(XSSFSheet sheet, int rowNum,
                                      CellStyle labelStyle, CellStyle valStyle,
                                      String label, String value) {
        Row row = sheet.createRow(rowNum);
        createCell(row, 0, label, labelStyle);
        createCell(row, 1, value, valStyle);
    }

    private static void addPriorityRow(XSSFSheet sheet, int rowNum,
                                       CellStyle priStyle, CellStyle valStyle,
                                       String priority, long count) {
        Row row = sheet.createRow(rowNum);
        createCell(row, 0, priority, priStyle);
        createCell(row, 1, String.valueOf(count), valStyle);
    }

    private static String ensureOutputDir() {
        String dir = System.getProperty("user.dir") +
                File.separator + OUTPUT_DIR;
        File f = new File(dir);
        if (!f.exists()) f.mkdirs();
        return dir;
    }
}