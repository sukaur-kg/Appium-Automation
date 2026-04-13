package utils.functional;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;

public class ExcelUtils {

    public static Object[][] getDeviceData(String filePath, String sheetName) throws Exception {

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(fis)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet not found: " + sheetName);
            }

            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            List<Object[]> data = new ArrayList<>();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String platform        = getCellValue(row.getCell(0), formatter, evaluator);
                String deviceName      = getCellValue(row.getCell(1), formatter, evaluator);
                String platformVersion = getCellValue(row.getCell(2), formatter, evaluator);
                String executionType   = getCellValue(row.getCell(3), formatter, evaluator);
                String port            = getCellValue(row.getCell(4), formatter, evaluator);
                String appPackage      = getCellValue(row.getCell(5), formatter, evaluator);
                String appActivity     = getCellValue(row.getCell(6), formatter, evaluator);
                String automationName  = getCellValue(row.getCell(7), formatter, evaluator);
                String bundleId        = getCellValue(row.getCell(8), formatter, evaluator);

                if (platform.isBlank() && deviceName.isBlank()) continue;

                data.add(new Object[]{
                        platform, deviceName, platformVersion,
                        executionType, port,
                        appPackage, appActivity, automationName,
                        bundleId
                });
            }

            return data.toArray(new Object[0][]);
        }
    }

    private static String getCellValue(Cell cell, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (cell == null) return "";
        return formatter.formatCellValue(cell, evaluator).trim();
    }
}
