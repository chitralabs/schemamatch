package io.github.chitralabs.schemamatch.core;

import java.util.List;

/**
 * Infers the predominant data type of a column from its string values.
 *
 * <p>Type precedence (most specific wins):
 * <ol>
 *   <li>INTEGER — all non-empty values parse as {@link Long}</li>
 *   <li>DECIMAL — all non-empty values parse as {@link Double}</li>
 *   <li>BOOLEAN — all non-empty values are true/false/yes/no/1/0</li>
 *   <li>DATE    — all non-empty values match one of several common date patterns</li>
 *   <li>STRING  — fallback</li>
 * </ol>
 */
public final class TypeInferrer {

    public enum ColumnType { INTEGER, DECIMAL, BOOLEAN, DATE, STRING }

    private TypeInferrer() {}

    /**
     * Infers the type of a column from a sample of its values.
     *
     * @param values non-null list of string values (may contain nulls and empty strings)
     * @return the inferred {@link ColumnType}
     */
    public static ColumnType infer(List<String> values) {
        if (values == null || values.isEmpty()) return ColumnType.STRING;

        boolean allInt     = true;
        boolean allDecimal = true;
        boolean allBool    = true;
        boolean allDate    = true;
        boolean hasNonEmpty = false;

        for (String v : values) {
            if (v == null || v.isBlank()) continue;
            hasNonEmpty = true;
            if (allInt     && !isInteger(v))  allInt     = false;
            if (allDecimal && !isDecimal(v))  allDecimal = false;
            if (allBool    && !isBoolean(v))  allBool    = false;
            if (allDate    && !isDate(v))     allDate    = false;
        }

        if (!hasNonEmpty) return ColumnType.STRING;
        if (allInt)     return ColumnType.INTEGER;
        if (allDecimal) return ColumnType.DECIMAL;
        if (allBool)    return ColumnType.BOOLEAN;
        if (allDate)    return ColumnType.DATE;
        return ColumnType.STRING;
    }

    // ---- Private helpers -----------------------------------------------

    private static boolean isInteger(String v) {
        try { Long.parseLong(v.trim()); return true; } catch (NumberFormatException e) { return false; }
    }

    private static boolean isDecimal(String v) {
        try { Double.parseDouble(v.trim()); return true; } catch (NumberFormatException e) { return false; }
    }

    private static boolean isBoolean(String v) {
        String lc = v.trim().toLowerCase();
        return lc.equals("true")  || lc.equals("false") ||
               lc.equals("yes")   || lc.equals("no")    ||
               lc.equals("1")     || lc.equals("0");
    }

    // Matches: yyyy-MM-dd, MM/dd/yyyy, dd-MM-yyyy, dd/MM/yyyy, yyyy/MM/dd
    private static final java.util.regex.Pattern DATE_PATTERN =
            java.util.regex.Pattern.compile(
                "^(\\d{4}-\\d{2}-\\d{2})" +       // ISO
                "|(\\d{2}/\\d{2}/\\d{4})" +        // US
                "|(\\d{2}-\\d{2}-\\d{4})" +        // EU dash
                "|(\\d{2}/\\d{2}/\\d{2})" +        // short
                "|(\\d{4}/\\d{2}/\\d{2})$"         // ISO slash
            );

    private static boolean isDate(String v) {
        return DATE_PATTERN.matcher(v.trim()).matches();
    }
}
