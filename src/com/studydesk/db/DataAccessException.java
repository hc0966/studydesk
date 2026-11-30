package com.studydesk.db;

/**
 * Unchecked wrapper around {@link java.sql.SQLException}. The UI can show a
 * friendly message without every method declaring a checked exception.
 */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
