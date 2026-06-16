package io.github.chitralabs.schemamatch.exception;

/** Thrown when a report cannot be generated or written. */
public class ReporterException extends SchemaMatchException {
    public ReporterException(String message) { super(message); }
    public ReporterException(String message, Throwable cause) { super(message, cause); }
}
