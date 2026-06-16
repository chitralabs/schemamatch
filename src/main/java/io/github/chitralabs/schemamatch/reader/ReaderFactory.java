package io.github.chitralabs.schemamatch.reader;

import io.github.chitralabs.schemamatch.exception.ReaderException;

/**
 * Selects the appropriate {@link DatasetReader} implementation based on
 * the file extension of the supplied path.
 *
 * <p>Supported extensions:
 * <table>
 *   <tr><th>Extension</th><th>Reader</th></tr>
 *   <tr><td>.csv</td><td>{@link CsvReader}</td></tr>
 *   <tr><td>.tsv</td><td>{@link CsvReader} (tab delimiter)</td></tr>
 *   <tr><td>.xlsx / .xls</td><td>{@link ExcelReader}</td></tr>
 *   <tr><td>.json</td><td>{@link JsonReader}</td></tr>
 * </table>
 */
public final class ReaderFactory {

    private ReaderFactory() {} // utility class

    /**
     * Returns a {@link DatasetReader} appropriate for the given file path.
     *
     * @param filePath path to the file to be read
     * @return reader instance (never {@code null})
     * @throws ReaderException if the file extension is not supported
     */
    public static DatasetReader forFile(String filePath) throws ReaderException {
        String lower = filePath.toLowerCase();
        if (lower.endsWith(".csv"))  return new CsvReader();
        if (lower.endsWith(".tsv"))  return new CsvReader('\t');
        if (lower.endsWith(".xlsx") || lower.endsWith(".xls")) return new ExcelReader();
        if (lower.endsWith(".json")) return new JsonReader();
        throw new ReaderException(
                "Unsupported file format for: " + filePath +
                ". Supported extensions: .csv, .tsv, .xlsx, .xls, .json");
    }
}
