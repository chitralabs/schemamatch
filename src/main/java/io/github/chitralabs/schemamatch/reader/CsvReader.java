package io.github.chitralabs.schemamatch.reader;

import io.github.chitralabs.schemamatch.exception.ReaderException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a CSV file into a {@link DatasetReader.Dataset} using only the
 * Java standard library — no external dependencies.
 *
 * <p>Supports:
 * <ul>
 *   <li>Quoted fields (RFC 4180) including embedded commas and newlines</li>
 *   <li>Escaped double-quotes ({@code ""})</li>
 *   <li>Configurable delimiter (default: comma)</li>
 *   <li>Empty files and single-row files</li>
 * </ul>
 */
public final class CsvReader implements DatasetReader {

    private final char delimiter;

    /** Creates a {@code CsvReader} with the default comma delimiter. */
    public CsvReader() {
        this(',');
    }

    /** Creates a {@code CsvReader} with a custom delimiter (e.g. {@code '\t'} for TSV). */
    public CsvReader(char delimiter) {
        this.delimiter = delimiter;
    }

    @Override
    public Dataset read(String filePath) throws ReaderException {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            List<List<String>> allRows = new ArrayList<>();
            String line;
            StringBuilder pending = null; // accumulates multi-line quoted field

            while ((line = br.readLine()) != null) {
                if (pending != null) {
                    pending.append('\n').append(line);
                    String joined = pending.toString();
                    if (isComplete(joined)) {
                        allRows.add(parseLine(joined));
                        pending = null;
                    }
                } else {
                    if (isComplete(line)) {
                        allRows.add(parseLine(line));
                    } else {
                        pending = new StringBuilder(line);
                    }
                }
            }

            if (allRows.isEmpty()) {
                return new Dataset(filePath, new ArrayList<>(), new ArrayList<>());
            }

            List<String> headers = allRows.get(0);
            List<List<String>> rows = allRows.subList(1, allRows.size());
            return new Dataset(filePath, headers, new ArrayList<>(rows));

        } catch (IOException e) {
            throw new ReaderException("Failed to read CSV file: " + filePath, e);
        }
    }

    // ---- Parsing internals ----------------------------------------------

    /**
     * Returns true if the accumulated line has no unclosed quote — meaning the
     * row is complete and can be parsed.
     */
    private boolean isComplete(String line) {
        int quoteCount = 0;
        boolean inQuote = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                quoteCount++;
                // escaped double-quote "" — skip both
                if (inQuote && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    i++;
                } else {
                    inQuote = !inQuote;
                }
            }
        }
        return !inQuote;
    }

    /**
     * Parses a single (possibly multi-line) CSV row into a list of field values.
     * Handles RFC 4180 quoting, embedded delimiters, and escaped double-quotes.
     */
    private List<String> parseLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        int len = line.length();

        for (int i = 0; i < len; i++) {
            char c = line.charAt(i);

            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < len && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++; // skip escaped quote
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == delimiter) {
                    fields.add(field.toString());
                    field.setLength(0);
                } else {
                    field.append(c);
                }
            }
        }
        fields.add(field.toString()); // last field
        return fields;
    }
}
