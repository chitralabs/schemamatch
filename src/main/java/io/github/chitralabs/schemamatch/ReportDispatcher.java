package io.github.chitralabs.schemamatch;

import io.github.chitralabs.schemamatch.exception.ReporterException;
import io.github.chitralabs.schemamatch.reporter.HtmlReporter;
import io.github.chitralabs.schemamatch.reporter.JsonReporter;

/**
 * Internal routing helper that selects the correct {@link io.github.chitralabs.schemamatch.reporter.DiffReporter}
 * based on the output file extension.
 *
 * <p>Called by {@link DiffResult#report(String)}.
 */
final class ReportDispatcher {

    private ReportDispatcher() {}

    static void dispatch(DiffResult result, String outputPath) {
        String lower = outputPath.toLowerCase();
        if (lower.endsWith(".html") || lower.endsWith(".htm")) {
            new HtmlReporter().write(result, outputPath);
        } else if (lower.endsWith(".json")) {
            new JsonReporter().write(result, outputPath);
        } else {
            throw new ReporterException(
                    "Unsupported report format for: " + outputPath +
                    ". Supported: .html, .json");
        }
    }
}
