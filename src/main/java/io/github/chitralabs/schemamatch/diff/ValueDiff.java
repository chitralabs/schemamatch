package io.github.chitralabs.schemamatch.diff;

import java.util.Objects;

/**
 * Represents the difference between a single cell value in the baseline and
 * the corresponding cell in the actual dataset.
 *
 * <p>A {@code ValueDiff} is embedded within a {@link RowDiff} to pinpoint
 * exactly which columns changed and by how much.
 */
public final class ValueDiff {

    private final String columnName;
    private final String baselineValue;
    private final String actualValue;
    private final ChangeType changeType;

    private ValueDiff(String columnName, String baselineValue, String actualValue, ChangeType changeType) {
        this.columnName    = Objects.requireNonNull(columnName, "columnName must not be null");
        this.baselineValue = baselineValue;
        this.actualValue   = actualValue;
        this.changeType    = Objects.requireNonNull(changeType, "changeType must not be null");
    }

    // ---- Factory methods -------------------------------------------------

    /**
     * Creates a {@code ValueDiff} for two values that differ.
     *
     * @param columnName    the column in which the change was detected
     * @param baselineValue the value in the baseline dataset (may be {@code null})
     * @param actualValue   the value in the actual dataset (may be {@code null})
     */
    public static ValueDiff changed(String columnName, String baselineValue, String actualValue) {
        return new ValueDiff(columnName, baselineValue, actualValue, ChangeType.CHANGED);
    }

    /**
     * Creates a {@code ValueDiff} for two values that are considered equal
     * (exact match or within numeric tolerance).
     */
    public static ValueDiff equal(String columnName, String value) {
        return new ValueDiff(columnName, value, value, ChangeType.EQUAL);
    }

    // ---- Accessors -------------------------------------------------------

    /** Returns the column name in which this value change was detected. */
    public String getColumnName() { return columnName; }

    /** Returns the value from the baseline dataset. May be {@code null}. */
    public String getBaselineValue() { return baselineValue; }

    /** Returns the value from the actual dataset. May be {@code null}. */
    public String getActualValue() { return actualValue; }

    /** Returns {@link ChangeType#CHANGED} or {@link ChangeType#EQUAL}. */
    public ChangeType getChangeType() { return changeType; }

    /** Returns {@code true} if this diff represents a real change (not EQUAL). */
    public boolean isChanged() { return changeType == ChangeType.CHANGED; }

    // ---- Object overrides ------------------------------------------------

    @Override
    public String toString() {
        return "ValueDiff{column='" + columnName + '\'' +
               ", baseline='" + baselineValue + '\'' +
               ", actual='" + actualValue + '\'' +
               ", type=" + changeType + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ValueDiff)) return false;
        ValueDiff that = (ValueDiff) o;
        return Objects.equals(columnName, that.columnName) &&
               Objects.equals(baselineValue, that.baselineValue) &&
               Objects.equals(actualValue, that.actualValue) &&
               changeType == that.changeType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(columnName, baselineValue, actualValue, changeType);
    }
}
