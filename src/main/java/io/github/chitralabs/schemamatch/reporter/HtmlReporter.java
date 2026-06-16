package io.github.chitralabs.schemamatch.reporter;

import io.github.chitralabs.schemamatch.DiffResult;
import io.github.chitralabs.schemamatch.diff.ChangeType;
import io.github.chitralabs.schemamatch.diff.ColumnDiff;
import io.github.chitralabs.schemamatch.diff.RowDiff;
import io.github.chitralabs.schemamatch.diff.ValueDiff;
import io.github.chitralabs.schemamatch.exception.ReporterException;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Generates a standalone HTML diff report — no external dependencies, no
 * JavaScript frameworks required.  The output is a single self-contained
 * {@code .html} file with inline CSS.
 */
public final class HtmlReporter implements DiffReporter {

    @Override
    public void write(DiffResult result, String outputPath) throws ReporterException {
        String html = buildHtml(result);
        Path path = Paths.get(outputPath);
        try {
            Files.write(path, html.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ReporterException("Failed to write HTML report to: " + outputPath, e);
        }
    }

    // ---- HTML construction ----------------------------------------------

    private String buildHtml(DiffResult r) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);

        pw.println("<!DOCTYPE html>");
        pw.println("<html lang=\"en\"><head>");
        pw.println("<meta charset=\"UTF-8\">");
        pw.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        pw.println("<title>schemamatch diff report</title>");
        pw.println("<style>");
        pw.println(CSS);
        pw.println("</style></head><body>");

        // Header
        pw.println("<h1>&#x1F4CA; schemamatch diff report</h1>");
        pw.printf("<p class=\"meta\">Generated: %s</p>%n",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        pw.printf("<p class=\"meta\">Baseline: <code>%s</code></p>%n", esc(r.getBaselinePath()));
        pw.printf("<p class=\"meta\">Actual:   <code>%s</code></p>%n", esc(r.getActualPath()));

        // Summary badges
        pw.println("<div class=\"summary\">");
        if (r.isIdentical()) {
            pw.println("<span class=\"badge equal\">&#x2705; Files are identical</span>");
        } else {
            pw.printf("<span class=\"badge changed\">%d column diff(s)</span>%n", r.getColumnDiffCount());
            pw.printf("<span class=\"badge changed\">%d row diff(s)</span>%n", r.getRowDiffCount());
        }
        pw.println("</div>");

        // Column diffs
        if (!r.getColumnDiffs().isEmpty()) {
            pw.println("<h2>Column differences</h2>");
            pw.println("<table><thead><tr><th>Change</th><th>Baseline column</th>"
                       + "<th>Actual column</th><th>Type change</th></tr></thead><tbody>");
            for (ColumnDiff cd : r.getColumnDiffs()) {
                String rowClass = cd.getChangeType() == ChangeType.ADDED     ? "inserted" :
                                  cd.getChangeType() == ChangeType.REMOVED   ? "deleted"  : "modified";
                pw.printf("<tr class=\"%s\"><td>%s</td><td>%s</td><td>%s</td><td>%s</td></tr>%n",
                        rowClass,
                        cd.getChangeType(),
                        nullOrDash(cd.getBaselineColumnName()),
                        nullOrDash(cd.getActualColumnName()),
                        cd.getBaselineType() != null
                                ? cd.getBaselineType() + " &rarr; " + cd.getActualType()
                                : "&mdash;");
            }
            pw.println("</tbody></table>");
        }

        // Row diffs
        if (!r.getRowDiffs().isEmpty()) {
            pw.println("<h2>Row differences</h2>");
            pw.println("<table><thead><tr><th>Row #</th><th>Key</th><th>Change</th>"
                       + "<th>Column</th><th>Baseline value</th><th>Actual value</th></tr></thead><tbody>");
            for (RowDiff rd : r.getRowDiffs()) {
                String rowClass = rd.getChangeType() == ChangeType.INSERTED ? "inserted" :
                                  rd.getChangeType() == ChangeType.DELETED  ? "deleted"  : "modified";
                if (rd.getValueDiffs().isEmpty()) {
                    pw.printf("<tr class=\"%s\"><td>%d</td><td>%s</td><td>%s</td>"
                              + "<td colspan=\"3\">&mdash;</td></tr>%n",
                            rowClass, rd.getRowIndex() + 1,
                            nullOrDash(rd.getKeyValue()), rd.getChangeType());
                } else {
                    boolean first = true;
                    int changedCount = (int) rd.getValueDiffs().stream().filter(ValueDiff::isChanged).count();
                    for (ValueDiff vd : rd.getValueDiffs()) {
                        if (!vd.isChanged()) continue;
                        if (first) {
                            pw.printf("<tr class=\"%s\"><td rowspan=\"%d\">%d</td>"
                                      + "<td rowspan=\"%d\">%s</td><td rowspan=\"%d\">%s</td>"
                                      + "<td>%s</td><td class=\"before\">%s</td><td class=\"after\">%s</td></tr>%n",
                                    rowClass,
                                    changedCount, rd.getRowIndex() + 1,
                                    changedCount, nullOrDash(rd.getKeyValue()),
                                    changedCount, rd.getChangeType(),
                                    esc(vd.getColumnName()),
                                    esc(vd.getBaselineValue()),
                                    esc(vd.getActualValue()));
                            first = false;
                        } else {
                            pw.printf("<tr class=\"%s\"><td>%s</td>"
                                      + "<td class=\"before\">%s</td><td class=\"after\">%s</td></tr>%n",
                                    rowClass,
                                    esc(vd.getColumnName()),
                                    esc(vd.getBaselineValue()),
                                    esc(vd.getActualValue()));
                        }
                    }
                }
            }
            pw.println("</tbody></table>");
        }

        pw.println("<footer><p>Generated by <strong>schemamatch</strong> "
                   + "— <a href=\"https://github.com/chitralabs/schemamatch\">github.com/chitralabs/schemamatch</a></p></footer>");
        pw.println("</body></html>");
        return sw.toString();
    }

    // ---- Helpers --------------------------------------------------------

    private static String esc(String s) {
        if (s == null) return "&mdash;";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String nullOrDash(String s) {
        return (s == null || s.isBlank()) ? "&mdash;" : esc(s);
    }

    // ---- Inline CSS -----------------------------------------------------

    private static final String CSS =
        "body{font-family:system-ui,Arial,sans-serif;margin:2rem;color:#212529;background:#fff}" +
        "h1{color:#0d6efd}h2{margin-top:2rem;border-bottom:1px solid #dee2e6;padding-bottom:.3rem}" +
        ".meta{color:#6c757d;font-size:.9rem;margin:.2rem 0}" +
        ".summary{margin:1rem 0}" +
        ".badge{display:inline-block;padding:.35em .65em;border-radius:.4rem;font-size:.85rem;margin-right:.5rem}" +
        ".badge.equal{background:#d1e7dd;color:#0f5132}" +
        ".badge.changed{background:#fff3cd;color:#664d03}" +
        "table{border-collapse:collapse;width:100%;font-size:.9rem;margin-top:.5rem}" +
        "th{background:#f8f9fa;padding:.5rem .75rem;text-align:left;border:1px solid #dee2e6}" +
        "td{padding:.4rem .75rem;border:1px solid #dee2e6;vertical-align:top}" +
        "tr.inserted{background:#d1e7dd}" +
        "tr.deleted{background:#f8d7da}" +
        "tr.modified{background:#fff3cd}" +
        ".before{text-decoration:line-through;color:#842029}" +
        ".after{color:#0f5132;font-weight:600}" +
        "footer{margin-top:3rem;padding-top:1rem;border-top:1px solid #dee2e6;font-size:.8rem;color:#6c757d}" +
        "code{background:#f8f9fa;padding:.1em .4em;border-radius:.2rem;font-size:.85em}";
}
