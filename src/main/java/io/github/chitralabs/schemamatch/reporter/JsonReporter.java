package io.github.chitralabs.schemamatch.reporter;

import io.github.chitralabs.schemamatch.DiffResult;
import io.github.chitralabs.schemamatch.diff.ColumnDiff;
import io.github.chitralabs.schemamatch.diff.RowDiff;
import io.github.chitralabs.schemamatch.diff.ValueDiff;
import io.github.chitralabs.schemamatch.exception.ReporterException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Writes a {@link DiffResult} as a JSON document.
 *
 * <p>Produces a self-describing structure compatible with downstream
 * tooling (dashboards, CI assertions, further processing).
 *
 * <p><strong>Dependency note:</strong> This reporter uses Jackson for serialisation,
 * which is declared {@code provided} scope — end-users must add Jackson to their
 * own classpath if they want JSON output.
 */
public final class JsonReporter implements DiffReporter {

    @Override
    public void write(DiffResult result, String outputPath) throws ReporterException {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper =
                    new com.fasterxml.jackson.databind.ObjectMapper();
            mapper.enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT);

            com.fasterxml.jackson.databind.node.ObjectNode root = mapper.createObjectNode();
            root.put("baselinePath", result.getBaselinePath());
            root.put("actualPath",   result.getActualPath());
            root.put("identical",    result.isIdentical());
            root.put("columnDiffCount", result.getColumnDiffCount());
            root.put("rowDiffCount",    result.getRowDiffCount());

            // Column diffs
            com.fasterxml.jackson.databind.node.ArrayNode colArray = mapper.createArrayNode();
            for (ColumnDiff cd : result.getColumnDiffs()) {
                com.fasterxml.jackson.databind.node.ObjectNode node = mapper.createObjectNode();
                node.put("changeType",          cd.getChangeType().name());
                node.put("baselineColumnName",  cd.getBaselineColumnName());
                node.put("actualColumnName",    cd.getActualColumnName());
                node.put("baselineType",        cd.getBaselineType());
                node.put("actualType",          cd.getActualType());
                colArray.add(node);
            }
            root.set("columnDiffs", colArray);

            // Row diffs
            com.fasterxml.jackson.databind.node.ArrayNode rowArray = mapper.createArrayNode();
            for (RowDiff rd : result.getRowDiffs()) {
                com.fasterxml.jackson.databind.node.ObjectNode node = mapper.createObjectNode();
                node.put("rowIndex",    rd.getRowIndex());
                node.put("keyValue",    rd.getKeyValue());
                node.put("changeType",  rd.getChangeType().name());

                com.fasterxml.jackson.databind.node.ArrayNode valArray = mapper.createArrayNode();
                for (ValueDiff vd : rd.getValueDiffs()) {
                    if (!vd.isChanged()) continue;
                    com.fasterxml.jackson.databind.node.ObjectNode vNode = mapper.createObjectNode();
                    vNode.put("column",        vd.getColumnName());
                    vNode.put("baselineValue", vd.getBaselineValue());
                    vNode.put("actualValue",   vd.getActualValue());
                    valArray.add(vNode);
                }
                node.set("valueDiffs", valArray);
                rowArray.add(node);
            }
            root.set("rowDiffs", rowArray);

            String json = mapper.writeValueAsString(root);
            Files.write(Paths.get(outputPath), json.getBytes(StandardCharsets.UTF_8));

        } catch (IOException e) {
            throw new ReporterException("Failed to write JSON report to: " + outputPath, e);
        }
    }
}
