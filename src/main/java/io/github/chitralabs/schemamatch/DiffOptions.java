package io.github.chitralabs.schemamatch;

/**
 * Fluent configuration object for a schema-match diff operation.
 *
 * <p>Obtain an instance via {@link SchemaMatcher#options()} and configure
 * before calling {@code .diff(baseline, actual)}.
 *
 * <pre>{@code
 * DiffResult result = SchemaMatcher.options()
 *         .keyColumn("id")
 *         .tolerance(0.01)
 *         .ignoreCase(true)
 *         .diff("before.csv", "after.csv");
 * }</pre>
 */
public final class DiffOptions {

    // ---- Defaults --------------------------------------------------------
    private String  keyColumn         = null;
    private double  numericTolerance  = 0.0;
    private boolean ignoreCase        = false;
    private boolean normalizeDates    = true;
    private boolean streamingMode     = false;
    private int     streamingBatchSize = 10_000;

    /** Package-private — use {@link SchemaMatcher#options()} to obtain. */
    DiffOptions() {}

    // ---- Fluent setters --------------------------------------------------

    /**
     * Sets the column used to match rows between baseline and actual datasets.
     * When {@code null} (default), rows are matched by their ordinal position.
     *
     * @param columnName name of the key column (case-sensitive)
     * @return {@code this} for chaining
     */
    public DiffOptions keyColumn(String columnName) {
        this.keyColumn = columnName;
        return this;
    }

    /**
     * Sets the relative numeric tolerance for comparing numeric cell values.
     * Two values {@code a} and {@code b} are considered equal when
     * {@code |a - b| / max(|a|, |b|) <= tolerance}.
     *
     * <p>Default: {@code 0.0} (exact match).
     *
     * @param tolerance fractional tolerance, e.g. {@code 0.01} for 1%
     */
    public DiffOptions tolerance(double tolerance) {
        if (tolerance < 0) throw new IllegalArgumentException("tolerance must be >= 0, got: " + tolerance);
        this.numericTolerance = tolerance;
        return this;
    }

    /**
     * When {@code true}, string comparisons are case-insensitive.
     * Default: {@code false}.
     */
    public DiffOptions ignoreCase(boolean ignoreCase) {
        this.ignoreCase = ignoreCase;
        return this;
    }

    /**
     * When {@code true} (default), common date formats are normalized
     * before comparison (e.g., {@code 2024-01-15} vs {@code 01/15/2024}).
     */
    public DiffOptions normalizeDates(boolean normalizeDates) {
        this.normalizeDates = normalizeDates;
        return this;
    }

    /**
     * Enables streaming mode for large files.  In streaming mode rows are
     * processed in batches of {@code batchSize} to keep heap usage bounded.
     *
     * @param batchSize number of rows to hold in memory at a time (default 10 000)
     */
    public DiffOptions streaming(int batchSize) {
        if (batchSize < 1) throw new IllegalArgumentException("batchSize must be >= 1");
        this.streamingMode      = true;
        this.streamingBatchSize = batchSize;
        return this;
    }

    /**
     * Convenience entry-point — runs a diff with the current options.
     *
     * @param baselinePath path to the baseline file
     * @param actualPath   path to the actual file
     * @return structured diff result
     */
    public DiffResult diff(String baselinePath, String actualPath) {
        return new SchemaMatcher(this).diff(baselinePath, actualPath);
    }

    // ---- Accessors (package-private) ------------------------------------

    String  getKeyColumn()          { return keyColumn; }
    double  getNumericTolerance()   { return numericTolerance; }
    boolean isIgnoreCase()          { return ignoreCase; }
    boolean isNormalizeDates()      { return normalizeDates; }
    boolean isStreamingMode()       { return streamingMode; }
    int     getStreamingBatchSize() { return streamingBatchSize; }
}
