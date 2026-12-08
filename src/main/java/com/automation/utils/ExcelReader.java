package com.automation.utils;

import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads tabular test data from Excel (.xlsx) workbooks using Apache POI.
 */
public final class ExcelReader {

    private static final Logger LOG = LoggerUtil.getLogger(ExcelReader.class);

    private ExcelReader() {
    }

    /**
     * Loads all non-header rows from the given sheet as a 2D Object array for TestNG DataProviders.
     *
     * @param resourcePath classpath-relative path (e.g. {@code testdata/login-data.xlsx})
     * @param sheetName    worksheet name
     * @return Object[][] where each row represents one test case invocation
     */
    public static Object[][] getSheetData(String resourcePath, String sheetName) {
        try (InputStream stream = openResource(resourcePath);
             Workbook workbook = WorkbookFactory.create(stream)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException(
                        "Sheet '" + sheetName + "' not found in workbook: " + resourcePath);
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                return new Object[0][0];
            }

            int columnCount = headerRow.getLastCellNum();
            DataFormatter formatter = new DataFormatter();
            List<Object[]> rows = new ArrayList<>();

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || isRowBlank(row, columnCount, formatter)) {
                    continue;
                }
                Object[] rowData = new Object[columnCount];
                for (int c = 0; c < columnCount; c++) {
                    rowData[c] = formatter.formatCellValue(row.getCell(c)).trim();
                }
                rows.add(rowData);
            }

            LOG.info("Loaded {} test data rows from {} [sheet={}]", rows.size(), resourcePath, sheetName);
            return rows.toArray(new Object[0][]);
        } catch (IOException e) {
            LOG.error("Failed to read Excel test data from {}", resourcePath, e);
            throw new IllegalStateException("Unable to read Excel test data: " + resourcePath, e);
        }
    }

    private static boolean isRowBlank(Row row, int columnCount, DataFormatter formatter) {
        for (int c = 0; c < columnCount; c++) {
            if (!formatter.formatCellValue(row.getCell(c)).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private static InputStream openResource(String resourcePath) throws IOException {
        InputStream stream = ExcelReader.class.getClassLoader().getResourceAsStream(resourcePath);
        if (stream != null) {
            return stream;
        }
        Path fallback = Paths.get("src", "test", "resources", resourcePath);
        if (Files.exists(fallback)) {
            return Files.newInputStream(fallback);
        }
        throw new IllegalStateException("Excel test data file not found: " + resourcePath);
    }
}
