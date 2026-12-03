package hu.nye.progtech.rushhour.persistence;

/**
 * Unchecked wrapper for database errors, so callers are not forced to handle SQLException.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
