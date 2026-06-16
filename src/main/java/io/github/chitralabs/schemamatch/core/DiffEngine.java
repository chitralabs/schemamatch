package io.github.chitralabs.schemamatch.core;

import io.github.chitralabs.schemamatch.DiffOptions;
import io.github.chitralabs.schemamatch.DiffResult;
import io.github.chitralabs.schemamatch.diff.*;
import io.github.chitralabs.schemamatch.reader.DatasetReader.Dataset;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core diff engine that computes column-level and row-level differences
 * between two {@link Dataset} instances.
 *
 * <p>This class is package-private — external callers use {@link io.github.chitralabs.schemamatch.SchemaMatcher}.
 */
public final class DiffEngine {

    private final DiffOptions       options;
    private final ValueComparator   comparator;

    public DiffEngine(DiffOptions options) {
        this.options    = options;
        this.comparator = new ValueComparator(options);
    }

    /**
     * Computes the full diff between two datasets.
     *
     * @param baseline the reference dataset
     * @param actual   the dataset under comparison
     * @return structured {@link DiffResult}
     */
    public DiffResult diff(Dataset baseline, Dataset actual) {
        List<ColumnDiff> columnDiffs = diffColumns(baseline, actual);
        List<RowDiff>    rowDiffs    = diffRows(baseline, actual);
        return new DiffResult(baseline.getSourcePath(), actual.getSourcePath(), columnDiffs, rowDiffs);
    }

    // ---- Column diffing -------------------------------------------------

    private List<ColumnDiff> diffColumns(Dataset baseline, Dataset actual) {
        List<ColumnDiff> result = new ArrayList<>();

        List<String> baseHeaders   = baseline.getHeaders();
        List<String> actualHeaders = actual.getHeaders();

        Set<String> baseSet   = new LinkedHashSet<>(baseHeaders);
        Set<String> actualSet = new LinkedHashSet<>(actualHeaders);

        // Removed columns
        for (String col : baseHeaders) {
            if (!actualSet.contains(col)) {
                result.add(ColumnDiff.removed(col));
            }
        }

        // Added columns
        for (String col : actualHeaders) {
            if (!baseSet.contains(col)) {
                result.add(ColumnDiff.added(col));
            }
        }

        // Type changes (for columns present in both)
        for (String col : baseHeaders) {
            if (!actualSet.contains(col)) continue;
            int bIdx = baseHeaders.indexOf(col);
            int aIdx = actualHeaders.indexOf(col);

            List<String> baseValues   = columnValues(baseline, bIdx);
            List<String> actualValues = columnValues(actual, aIdx);

            TypeInferrer.ColumnType baseType   = TypeInferrer.infer(baseValues);
            TypeInferrer.ColumnType actualType = TypeInferrer.infer(actualValues);

            if (baseType != actualType) {
                result.add(ColumnDiff.typeChanged(col, baseType.name(), actualType.name()));
            }
        }

        return result;
    }

    private List<String> columnValues(Dataset ds, int colIndex) {
        return ds.getRows().stream()
                 .map(row -> colIndex < row.size() ? row.get(colIndex) : "")
                 .collect(Collectors.toList());
    }

    // ---- Row diffing -----------------------------------------------------

    private List<RowDiff> diffRows(Dataset baseline, Dataset actual) {
        List<RowDiff> result = new ArrayList<>();

        String keyColumn = options.getKeyColumn();

        if (keyColumn != null) {
            diffRowsByKey(baseline, actual, keyColumn, result);
        } else {
            diffRowsByPosition(baseline, actual, result);
        }

        return result;
    }

    /** Row matching by key column value. */
    private void diffRowsByKey(Dataset baseline, Dataset actual,
                                String keyColumn, List<RowDiff> result) {
        List<String> baseHeaders   = baseline.getHeaders();
        List<String> actualHeaders = actual.getHeaders();

        int bKeyIdx = baseHeaders.indexOf(keyColumn);
        int aKeyIdx = actualHeaders.indexOf(keyColumn);

        if (bKeyIdx < 0 || aKeyIdx < 0) {
            // key column not found in one or both — fall back to positional
            diffRowsByPosition(baseline, actual, result);
            return;
        }

        // Index actual rows by key value
        Map<String, List<String>> actualByKey = new LinkedHashMap<>();
        for (int i = 0; i < actual.getRows().size(); i++) {
            List<String> row = actual.getRows().get(i);
            String key = aKeyIdx < row.size() ? row.get(aKeyIdx) : "";
            actualByKey.put(key, row);
        }

        Set<String> matchedKeys = new HashSet<>();

        // Check baseline rows
        for (int i = 0; i < baseline.getRows().size(); i++) {
            List<String> bRow = baseline.getRows().get(i);
            String key = bKeyIdx < bRow.size() ? bRow.get(bKeyIdx) : "";
            List<String> aRow = actualByKey.get(key);

            if (aRow == null) {
                result.add(RowDiff.deleted(i, key));
            } else {
                matchedKeys.add(key);
                List<ValueDiff> valueDiffs = diffValues(bRow, aRow, baseHeaders, actualHeaders);
                boolean hasChange = valueDiffs.stream().anyMatch(ValueDiff::isChanged);
                if (hasChange) {
                    result.add(RowDiff.modified(i, key, valueDiffs));
                }
            }
        }

        // Inserted rows (in actual but not in baseline)
        int insertIdx = baseline.getRows().size();
        for (Map.Entry<String, List<String>> e : actualByKey.entrySet()) {
            if (!matchedKeys.contains(e.getKey())) {
                result.add(RowDiff.inserted(insertIdx++, e.getKey()));
            }
        }
    }

    /** Positional row matching (when no key column is configured). */
    private void diffRowsByPosition(Dataset baseline, Dataset actual, List<RowDiff> result) {
        List<String> baseHeaders   = baseline.getHeaders();
        List<String> actualHeaders = actual.getHeaders();

        int maxRows = Math.max(baseline.getRows().size(), actual.getRows().size());

        for (int i = 0; i < maxRows; i++) {
            if (i >= baseline.getRows().size()) {
                result.add(RowDiff.inserted(i, null));
                continue;
            }
            if (i >= actual.getRows().size()) {
                result.add(RowDiff.deleted(i, null));
                continue;
            }
            List<String> bRow = baseline.getRows().get(i);
            List<String> aRow = actual.getRows().get(i);
            List<ValueDiff> valueDiffs = diffValues(bRow, aRow, baseHeaders, actualHeaders);
            boolean hasChange = valueDiffs.stream().anyMatch(ValueDiff::isChanged);
            if (hasChange) {
                result.add(RowDiff.modified(i, null, valueDiffs));
            }
        }
    }

    /**
     * Compares two rows cell-by-cell for columns present in the baseline header.
     * Extra columns in actual (newly added) are skipped at this level — they are
     * already captured as {@link ColumnDiff#added}.
     */
    private List<ValueDiff> diffValues(List<String> bRow, List<String> aRow,
                                        List<String> baseHeaders, List<String> actualHeaders) {
        List<ValueDiff> diffs = new ArrayList<>();
        for (int ci = 0; ci < baseHeaders.size(); ci++) {
            String col    = baseHeaders.get(ci);
            String bVal   = ci < bRow.size()   ? bRow.get(ci)   : "";
            int    aIdx   = actualHeaders.indexOf(col);
            String aVal   = (aIdx >= 0 && aIdx < aRow.size()) ? aRow.get(aIdx) : "";

            if (comparator.isEqual(bVal, aVal)) {
                diffs.add(ValueDiff.equal(col, bVal));
            } else {
                diffs.add(ValueDiff.changed(col, bVal, aVal));
            }
        }
        return diffs;
    }
}
