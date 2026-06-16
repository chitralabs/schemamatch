package io.github.chitralabs.schemamatch.diff;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a row-level difference between two datasets.
 *
 * <p>A {@code RowDiff} captures one of three change types:
 * <ul>
 *   <li>{@link ChangeType#INSERTED}  — row present in actual, absent in baseline</li>
 *   <li>{@link ChangeType#DELETED}   — row present in baseline, absent in actual</li>
 *   <li>{@link ChangeType#MODIFIED}  — row present in both but ≥1 value changed;
 *       see {@link #getValueDiffs()} for the per-column breakdown</li>
 * </ul>
 */
public final class RowDiff {

    private final int rowIndex;          // 0-based row number in the source file (header excluded)
    private final String keyValue;       // value of the key column, or null if no key configured
    private final ChangeType changeType;
    private final List<ValueDiff> valueDiffs;

    private RowDiff(int rowIndex, String keyValue, ChangeType changeType, List<ValueDiff> valueDiffs) {
        this.rowIndex    = rowIndex;
        this.keyValue    = keyValue;
        this.changeType  = Objects.requireNonNull(changeType, "changeType must not be null");
        this.valueDiffs  = valueDiffs != null
                           ? Collections.unmodifiableList(valueDiffs)
                           : Collections.emptyList();
    }

    // ---- Factory methods -------------------------------------------------

    /** Creates a diff for a row that was inserted in the actual dataset. */
    public static RowDiff inserted(int rowIndex, String keyValue) {
        return new RowDiff(rowIndex, keyValue, ChangeType.INSERTED, null);
    }

    /** Creates a diff for a row that was deleted from the actual dataset. */
    public static RowDiff deleted(int rowIndex, String keyValue) {
        return new RowDiff(rowIndex, keyValue, ChangeType.DELETED, null);
    }

    /**
     * Creates a diff for a row that exists in both datasets but contains
     * differing values.
     *
     * @param rowIndex   0-based index of the row in the baseline
     * @param keyValue   value of the key column (or {@code null})
     * @param valueDiffs per-column value differences (must contain ≥1 changed diff)
     */
    public static RowDiff modified(int rowIndex, String keyValue, List<ValueDiff> valueDiffs) {
        return new RowDiff(rowIndex, keyValue, ChangeType.MODIFIED,
                Objects.requireNonNull(valueDiffs, "valueDiffs must not be null"));
    }

    // ---- Accessors -------------------------------------------------------

    /** Returns the 0-based row index in the source file (excluding the header row). */
    public int getRowIndex() { return rowIndex; }

    /**
     * Returns the value of the configured key column for this row, or
     * {@code null} if no key column was set in {@code DiffOptions}.
     */
    public String getKeyValue() { return keyValue; }

    /** Returns the classification of this row-level change. */
    public ChangeType getChangeType() { return changeType; }

    /**
     * Returns the per-column value differences for {@link ChangeType#MODIFIED} rows.
     * Returns an empty list for {@link ChangeType#INSERTED} and {@link ChangeType#DELETED}.
     */
    public List<ValueDiff> getValueDiffs() { return valueDiffs; }

    /**
     * Convenience method — returns only the {@link ValueDiff} entries that
     * represent actual changes (i.e., filters out {@link ChangeType#EQUAL} entries).
     */
    public List<ValueDiff> getChangedValues() {
        return valueDiffs.stream()
                         .filter(ValueDiff::isChanged)
                         .collect(java.util.stream.Collectors.toList());
    }

    // ---- Object overrides ------------------------------------------------

    @Override
    public String toString() {
        return "RowDiff{rowIndex=" + rowIndex +
               ", keyValue='" + keyValue + '\'' +
               ", changeType=" + changeType +
               ", valueDiffs=" + valueDiffs + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RowDiff)) return false;
        RowDiff that = (RowDiff) o;
        return rowIndex == that.rowIndex &&
               changeType == that.changeType &&
               Objects.equals(keyValue, that.keyValue) &&
               Objects.equals(valueDiffs, that.valueDiffs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rowIndex, keyValue, changeType, valueDiffs);
    }
}
