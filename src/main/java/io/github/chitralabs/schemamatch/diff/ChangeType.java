package io.github.chitralabs.schemamatch.diff;

/**
 * Classifies the nature of a detected change between two datasets.
 *
 * <p>Used in {@link ColumnDiff}, {@link RowDiff}, and {@link ValueDiff} to
 * indicate what kind of difference was found at each granularity level.
 */
public enum ChangeType {

    // ---- Column-level changes ----

    /** Column exists in baseline but not in actual dataset. */
    REMOVED,

    /** Column exists in actual but not in baseline dataset. */
    ADDED,

    /**
     * Column appears to have been renamed (heuristic match by position or
     * content similarity when no key column is configured).
     */
    RENAMED,

    /**
     * Column exists in both datasets but the inferred data type changed
     * (e.g., numeric in baseline, string in actual).
     */
    TYPE_CHANGED,

    // ---- Row-level changes ----

    /** Row exists in baseline but was not found in actual (by key column match). */
    DELETED,

    /** Row exists in actual but was not found in baseline. */
    INSERTED,

    /** Row exists in both datasets but one or more values differ. */
    MODIFIED,

    // ---- Value-level changes ----

    /** The two values are identical (or within numeric tolerance). */
    EQUAL,

    /** The two values differ. */
    CHANGED
}
