package io.github.chitralabs.schemamatch.diff;

import java.util.Objects;

/**
 * Represents a schema-level difference between two datasets at the column level.
 *
 * <p>A {@code ColumnDiff} captures one of four change types:
 * <ul>
 *   <li>{@link ChangeType#ADDED}       — column present in actual, absent in baseline</li>
 *   <li>{@link ChangeType#REMOVED}     — column present in baseline, absent in actual</li>
 *   <li>{@link ChangeType#RENAMED}     — column heuristically matched by position/content</li>
 *   <li>{@link ChangeType#TYPE_CHANGED} — column present in both but data type differs</li>
 * </ul>
 */
public final class ColumnDiff {

    private final String baselineColumnName;
    private final String actualColumnName;
    private final ChangeType changeType;
    private final String baselineType;
    private final String actualType;

    private ColumnDiff(Builder builder) {
        this.baselineColumnName = builder.baselineColumnName;
        this.actualColumnName   = builder.actualColumnName;
        this.changeType         = Objects.requireNonNull(builder.changeType, "changeType must not be null");
        this.baselineType       = builder.baselineType;
        this.actualType         = builder.actualType;
    }

    // ---- Accessors -------------------------------------------------------

    /**
     * Returns the column name as it appeared in the baseline dataset,
     * or {@code null} for {@link ChangeType#ADDED} diffs.
     */
    public String getBaselineColumnName() { return baselineColumnName; }

    /**
     * Returns the column name as it appeared in the actual dataset,
     * or {@code null} for {@link ChangeType#REMOVED} diffs.
     */
    public String getActualColumnName() { return actualColumnName; }

    /** Returns the classification of this column-level change. */
    public ChangeType getChangeType() { return changeType; }

    /**
     * Returns the inferred data type of the column in the baseline dataset,
     * populated only for {@link ChangeType#TYPE_CHANGED} diffs.
     */
    public String getBaselineType() { return baselineType; }

    /**
     * Returns the inferred data type of the column in the actual dataset,
     * populated only for {@link ChangeType#TYPE_CHANGED} diffs.
     */
    public String getActualType() { return actualType; }

    // ---- Factory helpers -------------------------------------------------

    /** Creates a diff representing a column that was added in the actual dataset. */
    public static ColumnDiff added(String actualColumnName) {
        return new Builder().actualColumnName(actualColumnName).changeType(ChangeType.ADDED).build();
    }

    /** Creates a diff representing a column that was removed from the actual dataset. */
    public static ColumnDiff removed(String baselineColumnName) {
        return new Builder().baselineColumnName(baselineColumnName).changeType(ChangeType.REMOVED).build();
    }

    /** Creates a diff representing a column that appears to have been renamed. */
    public static ColumnDiff renamed(String baselineColumnName, String actualColumnName) {
        return new Builder()
                .baselineColumnName(baselineColumnName)
                .actualColumnName(actualColumnName)
                .changeType(ChangeType.RENAMED)
                .build();
    }

    /** Creates a diff representing a column whose inferred type changed. */
    public static ColumnDiff typeChanged(String columnName, String baselineType, String actualType) {
        return new Builder()
                .baselineColumnName(columnName)
                .actualColumnName(columnName)
                .changeType(ChangeType.TYPE_CHANGED)
                .baselineType(baselineType)
                .actualType(actualType)
                .build();
    }

    // ---- Object overrides ------------------------------------------------

    @Override
    public String toString() {
        return "ColumnDiff{" +
               "changeType=" + changeType +
               ", baseline='" + baselineColumnName + '\'' +
               ", actual='" + actualColumnName + '\'' +
               ", baselineType='" + baselineType + '\'' +
               ", actualType='" + actualType + '\'' +
               '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ColumnDiff)) return false;
        ColumnDiff that = (ColumnDiff) o;
        return changeType == that.changeType &&
               Objects.equals(baselineColumnName, that.baselineColumnName) &&
               Objects.equals(actualColumnName, that.actualColumnName) &&
               Objects.equals(baselineType, that.baselineType) &&
               Objects.equals(actualType, that.actualType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(changeType, baselineColumnName, actualColumnName, baselineType, actualType);
    }

    // ---- Builder ---------------------------------------------------------

    /** Builder for {@link ColumnDiff}. */
    public static final class Builder {
        private String baselineColumnName;
        private String actualColumnName;
        private ChangeType changeType;
        private String baselineType;
        private String actualType;

        public Builder baselineColumnName(String v) { this.baselineColumnName = v; return this; }
        public Builder actualColumnName(String v)   { this.actualColumnName   = v; return this; }
        public Builder changeType(ChangeType v)     { this.changeType         = v; return this; }
        public Builder baselineType(String v)       { this.baselineType       = v; return this; }
        public Builder actualType(String v)         { this.actualType         = v; return this; }

        public ColumnDiff build() { return new ColumnDiff(this); }
    }
}
