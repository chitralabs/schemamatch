package io.github.chitralabs.schemamatch.exception;

/**
 * Root exception for all schemamatch errors.
 */
public class SchemaMatchException extends RuntimeException {
    public SchemaMatchException(String message) { super(message); }
    public SchemaMatchException(String message, Throwable cause) { super(message, cause); }
}
