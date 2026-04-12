//package utils.functional;
//import org.apache.poi.ss.usermodel.*;
//import java.io.FileInputStream;
//import java.util.ArrayList;
//import java.util.List;
//
// public class ExcelUtils {
//
//    public static Object[][] getDeviceData(String filePath, String sheetName) throws Exception {
//
//        FileInputStream fis = new FileInputStream(filePath);
//        Workbook workbook = WorkbookFactory.create(fis);
//        Sheet sheet = workbook.getSheet(sheetName);
//
//        int rowCount = sheet.getPhysicalNumberOfRows();
//        List<Object[]> data = new ArrayList<>();
//
//        for (int i = 1; i < rowCount; i++) { // skip header
//            Row row = sheet.getRow(i);
//            String platform        = getCellValue(row.getCell(0));
//            String deviceName      = getCellValue(row.getCell(1));
//            String version         = getCellValue(row.getCell(2));
//            String executionType   = getCellValue(row.getCell(3));
//            String port            = getCellValue(row.getCell(4));
//            data.add(new Object[]{platform, deviceName, version, executionType, port});
//        }
//
//        workbook.close();
//        return data.toArray(new Object[0][]);
//    }
//     private static String getCellValue(Cell cell) {
//        if (cell == null) return null;
//        switch (cell.getCellType()) {
//            case STRING: return cell.getStringCellValue();
//            case NUMERIC: return String.valueOf(cell.getNumericCellValue());
//            case BLANK: return null;
//            default: return cell.toString(); } }
//
//}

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

            for (int i = 1; i <= sheet.getLastRowNum(); i++) { // skip header
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String platform      = getCellValue(row.getCell(0), formatter, evaluator);
                String deviceName    = getCellValue(row.getCell(1), formatter, evaluator);
                String version       = getCellValue(row.getCell(2), formatter, evaluator);
                String executionType = getCellValue(row.getCell(3), formatter, evaluator);
                String port          = getCellValue(row.getCell(4), formatter, evaluator);

                // skip completely empty rows
                if (platform.isBlank() && deviceName.isBlank() && version.isBlank()
                        && executionType.isBlank() && port.isBlank()) {
                    continue;
                }

                data.add(new Object[]{platform, deviceName, version, executionType, port});
            }

            return data.toArray(new Object[0][]);
        }
    }

    private static String getCellValue(Cell cell, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (cell == null) return "";
        return formatter.formatCellValue(cell, evaluator).trim();
    }
}
