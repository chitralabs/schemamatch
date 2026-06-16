package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.core.DiffEngine;
import io.github.chitralabs.schemamatch.exception.ReaderException;
import io.github.chitralabs.schemamatch.reader.DatasetReader;
import io.github.chitralabs.schemamatch.reader.ReaderFactory;

/**
 * Primary entry point for the <strong>schemamatch</strong> library.
 *
 * <p>Provides static convenience methods for the common case, and a fluent
 * builder ({@link #options()}) for fine-grained control.
 *
 * <h2>Quick start</h2>
 * <pre>{@code
 * // One-liner: diff two CSV files
 * DiffResult r = SchemaMatcher.diff("baseline.csv", "actual.csv");
 * System.out.println(r.isIdentical());
 *
 * // With HTML report
 * SchemaMatcher.diff("before.xlsx", "after.xlsx").report("diff-report.html");
 *
 * // With options
 * DiffResult r2 = SchemaMatcher.options()
 *         .keyColumn("id")
 *         .tolerance(0.01)
 *         .ignoreCase(true)
 *         .diff("v1.csv", "v2.csv");
 * }</pre>
 */
public final class SchemaMatcher {

    private final DiffOptions options;

    /**
     * Creates a {@code SchemaMatcher} with the supplied options.
     * Use {@link #options()} to build options fluently.
     */
    SchemaMatcher(DiffOptions options) {
        this.options = options;
    }

    // ---- Static convenience API -----------------------------------------

    /**
     * Diffs two files using default options (positional row matching,
     * exact value comparison, no date normalisation override).
     *
     * <p>The file format is inferred from the extension ({@code .csv},
     * {@code .tsv}, {@code .xlsx}, {@code .xls}, {@code .json}).
     *
     * @param baselinePath path to the baseline (reference) file
     * @param actualPath   path to the actual (result-under-test) file
     * @return structured diff result
     * @throws ReaderException if either file cannot be read
     */
    public static DiffResult diff(String baselinePath, String actualPath) {
        return new SchemaMatcher(new DiffOptions()).diff(baselinePath, actualPath);
    }

    /**
     * Returns a fluent {@link DiffOptions} builder for configuring a diff
     * operation before executing it.
     *
     * <pre>{@code
     * DiffResult r = SchemaMatcher.options()
     *         .keyColumn("customer_id")
     *         .tolerance(0.005)
     *         .diff("q1.csv", "q2.csv");
     * }</pre>
     */
    public static DiffOptions options() {
        return new DiffOptions();
    }

    // ---- Instance API (called by DiffOptions.diff()) --------------------

    /**
     * Executes the diff with the configured options.
     *
     * @param baselinePath path to the baseline file
     * @param actualPath   path to the actual file
     * @return structured diff result
     */
    public DiffResult diff(String baselinePath, String actualPath) {
        DatasetReader baselineReader = ReaderFactory.forFile(baselinePath);
        DatasetReader actualReader   = ReaderFactory.forFile(actualPath);

        DatasetReader.Dataset baseline = baselineReader.read(baselinePath);
        DatasetReader.Dataset actual   = actualReader.read(actualPath);

        return new DiffEngine(options).diff(baseline, actual);
    }
}
