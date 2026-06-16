package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.diff.ColumnDiff;
import io.github.chitralabs.schemamatch.diff.RowDiff;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Aggregated result of a schema-match diff operation.
 *
 * <p>Contains the full list of column-level and row-level differences
 * found between two datasets, plus summary counters for quick inspection.
 *
 * <pre>{@code
 * DiffResult r = SchemaMatcher.diff("baseline.csv", "actual.csv");
 * System.out.println("Columns changed: " + r.getColumnDiffCount());
 * System.out.println("Rows changed:    " + r.getRowDiffCount());
 * if (r.isIdentical()) System.out.println("Files are identical");
 * }</pre>
 */
public final class DiffResult {

    private final List<ColumnDiff> columnDiffs;
    private final List<RowDiff>    rowDiffs;
    private final String           baselinePath;
    private final String           actualPath;

    DiffResult(String baselinePath, String actualPath,
               List<ColumnDiff> columnDiffs, List<RowDiff> rowDiffs) {
        this.baselinePath = baselinePath;
        this.actualPath   = actualPath;
        this.columnDiffs  = Collections.unmodifiableList(
                Objects.requireNonNull(columnDiffs, "columnDiffs must not be null"));
        this.rowDiffs     = Collections.unmodifiableList(
                Objects.requireNonNull(rowDiffs, "rowDiffs must not be null"));
    }

    // ---- Summary accessors -----------------------------------------------

    /** Returns {@code true} if no column or row differences were detected. */
    public boolean isIdentical() {
        return columnDiffs.isEmpty() && rowDiffs.isEmpty();
    }

    /** Returns the total number of column-level differences. */
    public int getColumnDiffCount() { return columnDiffs.size(); }

    /** Returns the total number of row-level differences (inserted + deleted + modified). */
    public int getRowDiffCount() { return rowDiffs.size(); }

    // ---- Detail accessors ------------------------------------------------

    /** Returns an unmodifiable list of all column-level differences. */
    public List<ColumnDiff> getColumnDiffs() { return columnDiffs; }

    /** Returns an unmodifiable list of all row-level differences. */
    public List<RowDiff> getRowDiffs() { return rowDiffs; }

    /** Returns the path of the baseline file that was compared. */
    public String getBaselinePath() { return baselinePath; }

    /** Returns the path of the actual file that was compared. */
    public String getActualPath() { return actualPath; }

    // ---- Reporting shortcut ---------------------------------------------

    /**
     * Writes a diff report to the given output path, auto-detecting format
     * from the file extension ({@code .html}, {@code .json}, {@code .xlsx}).
     *
     * @param outputPath destination path for the report
     * @return {@code this} for chaining
     */
    public DiffResult report(String outputPath) {
        ReportDispatcher.dispatch(this, outputPath);
        return this;
    }

    // ---- Object overrides -----------------------------------------------

    @Override
    public String toString() {
        return "DiffResult{" +
               "baseline='" + baselinePath + '\'' +
               ", actual='" + actualPath + '\'' +
               ", columnDiffs=" + columnDiffs.size() +
               ", rowDiffs=" + rowDiffs.size() + '}';
    }
}
