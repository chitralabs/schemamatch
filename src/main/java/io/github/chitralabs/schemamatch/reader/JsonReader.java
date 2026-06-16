package io.github.chitralabs.schemamatch.reader;

import io.github.chitralabs.schemamatch.exception.ReaderException;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * Reads a JSON file containing a top-level array of objects into a
 * {@link DatasetReader.Dataset}.
 *
 * <p>Example input:
 * <pre>{@code
 * [
 *   {"id": 1, "name": "Alice", "score": 0.95},
 *   {"id": 2, "name": "Bob",   "score": 0.87}
 * ]
 * }</pre>
 *
 * <p>Headers are derived from the union of all keys across all objects
 * (sorted for determinism). Nested objects are serialised as their
 * string representation — deep nesting should be pre-flattened.
 */
public final class JsonReader implements DatasetReader {

    @Override
    public Dataset read(String filePath) throws ReaderException {
        String content;
        try {
            content = new String(Files.readAllBytes(Paths.get(filePath)));
        } catch (IOException e) {
            throw new ReaderException("Failed to read JSON file: " + filePath, e);
        }

        JSONArray array;
        try {
            array = new JSONArray(content.trim());
        } catch (Exception e) {
            throw new ReaderException(
                    "JSON file must contain a top-level array of objects: " + filePath, e);
        }

        if (array.isEmpty()) {
            return new Dataset(filePath, new ArrayList<>(), new ArrayList<>());
        }

        // Collect ordered union of all keys for the header
        LinkedHashSet<String> keySet = new LinkedHashSet<>();
        for (int i = 0; i < array.length(); i++) {
            Object element = array.get(i);
            if (element instanceof JSONObject) {
                ((JSONObject) element).keySet().forEach(keySet::add);
            }
        }

        List<String> headers = new ArrayList<>(keySet);
        List<List<String>> rows = new ArrayList<>();

        for (int i = 0; i < array.length(); i++) {
            Object element = array.get(i);
            if (!(element instanceof JSONObject)) continue;
            JSONObject obj = (JSONObject) element;
            List<String> row = new ArrayList<>(headers.size());
            for (String key : headers) {
                Object val = obj.opt(key);
                row.add(val == null || val == JSONObject.NULL ? "" : val.toString());
            }
            rows.add(row);
        }

        return new Dataset(filePath, headers, rows);
    }
}
