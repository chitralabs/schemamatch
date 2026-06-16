package io.github.chitralabs.schemamatch.exception;

/** Thrown when a file cannot be read or parsed by a {@link io.github.chitralabs.schemamatch.reader.DatasetReader}. */
public class ReaderException extends SchemaMatchException {
    public ReaderException(String message) { super(message); }
    public ReaderException(String message, Throwable cause) { super(message, cause); }
}
