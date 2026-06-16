package io.github.chitralabs.schemamatch.core;

import io.github.chitralabs.schemamatch.DiffOptions;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

/**
 * Compares two string cell values according to the configured {@link DiffOptions}.
 *
 * <p>Comparison rules applied in order:
 * <ol>
 *   <li>Null / blank equality</li>
 *   <li>Date normalisation (if enabled) — both sides parsed to ISO then compared</li>
 *   <li>Numeric tolerance (if &gt; 0) — values parsed as {@code double}</li>
 *   <li>Case-insensitive string match (if enabled)</li>
 *   <li>Exact string match</li>
 * </ol>
 */
public final class ValueComparator {

    private static final List<DateTimeFormatter> DATE_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("MM/dd/yy"),
            DateTimeFormatter.ofPattern("dd/MM/yy")
    );

    private final DiffOptions options;

    public ValueComparator(DiffOptions options) {
        this.options = options;
    }

    /**
     * Returns {@code true} if the two values should be considered equal
     * under the configured options.
     *
     * @param baseline value from the baseline dataset (may be {@code null})
     * @param actual   value from the actual dataset (may be {@code null})
     */
    public boolean isEqual(String baseline, String actual) {
        // Null / blank normalization
        boolean baselineBlank = (baseline == null || baseline.isBlank());
        boolean actualBlank   = (actual   == null || actual.isBlank());
        if (baselineBlank && actualBlank) return true;
        if (baselineBlank || actualBlank) return false;

        String b = baseline.trim();
        String a = actual.trim();

        // Date normalization
        if (options.isNormalizeDates()) {
            LocalDate bd = parseDate(b);
            LocalDate ad = parseDate(a);
            if (bd != null && ad != null) return bd.equals(ad);
        }

        // Numeric tolerance
        if (options.getNumericTolerance() > 0.0) {
            try {
                double bv = Double.parseDouble(b);
                double av = Double.parseDouble(a);
                double max = Math.max(Math.abs(bv), Math.abs(av));
                if (max == 0.0) return bv == av;
                return Math.abs(bv - av) / max <= options.getNumericTolerance();
            } catch (NumberFormatException ignored) {
                // not numeric — fall through
            }
        }

        // Case-insensitive string match
        if (options.isIgnoreCase()) return b.equalsIgnoreCase(a);

        // Exact match
        return b.equals(a);
    }

    // ---- Private helpers ------------------------------------------------

    private LocalDate parseDate(String value) {
        for (DateTimeFormatter fmt : DATE_FORMATTERS) {
            try { return LocalDate.parse(value, fmt); } catch (DateTimeParseException ignored) {}
        }
        return null;
    }
}
