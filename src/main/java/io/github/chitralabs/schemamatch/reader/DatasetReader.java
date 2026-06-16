package io.github.chitralabs.schemamatch.reader;

import io.github.chitralabs.schemamatch.exception.ReaderException;

import java.util.List;

/**
 * Contract for reading a tabular dataset from a file into an in-memory
 * representation consumed by the diff engine.
 *
 * <p>Implementations must be stateless — a new instance per file read
 * is acceptable.  The returned {@link Dataset} carries both the header
 * and all data rows as {@code List<String>} to keep the core engine
 * dependency-free.
 */
public interface DatasetReader {

    /**
     * Reads the file at {@code filePath} and returns a {@link Dataset}.
     *
     * @param filePath absolute or relative path to the source file
     * @return parsed dataset with headers and rows
     * @throws ReaderException if the file cannot be read or parsed
     */
    Dataset read(String filePath) throws ReaderException;

    // ---- Inner DTO -------------------------------------------------------

    /**
     * Simple container for a parsed tabular dataset.
     *
     * <p>Rows are represented as {@code List<String>} — every value is
     * a string at this layer; type inference happens in the diff engine.
     */
    final class Dataset {

        private final List<String>       headers;
        private final List<List<String>> rows;
        private final String             sourcePath;

        public Dataset(String sourcePath, List<String> headers, List<List<String>> rows) {
            this.sourcePath = sourcePath;
            this.headers    = java.util.Collections.unmodifiableList(
                    java.util.Objects.requireNonNull(headers));
            this.rows       = java.util.Collections.unmodifiableList(
                    java.util.Objects.requireNonNull(rows));
        }

        /** Returns the header row (column names in order). */
        public List<String> getHeaders() { return headers; }

        /** Returns all data rows — each row is a list of string values aligned to headers. */
        public List<List<String>> getRows() { return rows; }

        /** Returns the file path from which this dataset was loaded. */
        public String getSourcePath() { return sourcePath; }

        /** Convenience: number of data rows (excluding header). */
        public int getRowCount() { return rows.size(); }

        /** Convenience: number of columns. */
        public int getColumnCount() { return headers.size(); }
    }
}
