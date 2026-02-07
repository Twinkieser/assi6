package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {

    public static class TestRow {
        public final String testId;
        public final String username;
        public final String password;
        public final String expected;

        public TestRow(String testId, String username, String password, String expected) {
            this.testId = testId;
            this.username = username;
            this.password = password;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return "TestRow{" +
                    "testId='" + testId + '\'' +
                    ", username='" + username + '\'' +
                    ", password='" + password + '\'' +
                    ", expected='" + expected + '\'' +
                    '}';
        }
    }

    public static List<TestRow> read(String resourcePath) {
        List<TestRow> rows = new ArrayList<>();

        try (InputStream is = ExcelReader.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new RuntimeException("Excel not found in resources: " + resourcePath +
                        " (put it in src/test/resources)");
            }

            try (Workbook wb = new XSSFWorkbook(is)) {
                Sheet sheet = wb.getSheetAt(0);
                DataFormatter fmt = new DataFormatter();

                for (int i = 1; i <= sheet.getLastRowNum(); i++) { // skip header
                    Row r = sheet.getRow(i);
                    if (r == null) continue;

                    String testId = cell(fmt, r, 0);
                    String username = cell(fmt, r, 1);
                    String password = cell(fmt, r, 2);
                    String expected = cell(fmt, r, 3);

                    // skip fully empty rows
                    if (testId.isEmpty() && username.isEmpty() && password.isEmpty() && expected.isEmpty()) {
                        continue;
                    }

                    rows.add(new TestRow(testId, username, password, expected));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to read Excel: " + e.getMessage(), e);
        }

        // Быстрая проверка: чтобы сразу увидеть проблему, если expected пустой
        for (TestRow row : rows) {
            if (row.expected == null || row.expected.trim().isEmpty()) {
                throw new RuntimeException("Expected column is empty for row: " + row);
            }
        }

        return rows;
    }

    private static String cell(DataFormatter fmt, Row row, int idx) {
        Cell c = row.getCell(idx, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        String v = (c == null) ? "" : fmt.formatCellValue(c);
        return v == null ? "" : v.trim();
    }
}
