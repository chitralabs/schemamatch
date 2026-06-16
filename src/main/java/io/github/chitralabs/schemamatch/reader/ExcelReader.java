package io.github.chitralabs.schemamatch.reader;

import io.github.chitralabs.schemamatch.exception.ReaderException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads an Excel file (.xlsx or .xls) using Apache POI.
 *
 * <p><strong>Dependency note:</strong> Apache POI is declared {@code provided}
 * scope in the Maven POM — it is used only at compile time and test time.
 * End-users who need Excel support must add POI to their own classpath.
 * The {@link ReaderFactory} only routes {@code .xlsx}/{@code .xls} files
 * to this reader, so projects using only CSV/JSON remain dependency-free.
 *
 * <p>Reads the first sheet of the workbook. Merged cells are expanded using
 * the cell's cached value. Empty rows are skipped.
 */
public final class ExcelReader implements DatasetReader {

    @Override
    public Dataset read(String filePath) throws ReaderException {
        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = openWorkbook(filePath, fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            List<List<String>> allRows = new ArrayList<>();

            DataFormatter formatter = new DataFormatter();

            for (Row row : sheet) {
                List<String> cells = new ArrayList<>();
                boolean hasData = false;
                for (int ci = 0; ci <= row.getLastCellNum(); ci++) {
                    Cell cell = row.getCell(ci, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
                    String value = cell == null ? "" : formatter.formatCellValue(cell);
                    cells.add(value);
                    if (!value.isBlank()) hasData = true;
                }
                if (hasData) allRows.add(cells);
            }

            if (allRows.isEmpty()) {
                return new Dataset(filePath, new ArrayList<>(), new ArrayList<>());
            }

            List<String> headers = allRows.get(0);
            List<List<String>> rows = new ArrayList<>(allRows.subList(1, allRows.size()));
            return new Dataset(filePath, headers, rows);

        } catch (IOException e) {
            throw new ReaderException("Failed to read Excel file: " + filePath, e);
        }
    }

    private Workbook openWorkbook(String filePath, FileInputStream fis) throws IOException {
        if (filePath.toLowerCase().endsWith(".xls")) {
            return new HSSFWorkbook(fis);
        }
        return new XSSFWorkbook(fis);
    }
}
