package io.github.chitralabs.schemamatch.reporter;

import io.github.chitralabs.schemamatch.DiffResult;
import io.github.chitralabs.schemamatch.exception.ReporterException;

/**
 * Contract for writing a {@link DiffResult} to an output file.
 *
 * <p>Implementations must write the report atomically — a partially-written
 * file should not be left on disk if an error occurs.
 */
public interface DiffReporter {

    /**
     * Writes the diff report to the specified output path.
     *
     * @param result     the diff result to report
     * @param outputPath path to the output file (will be created or overwritten)
     * @throws ReporterException if the report cannot be written
     */
    void write(DiffResult result, String outputPath) throws ReporterException;
}
