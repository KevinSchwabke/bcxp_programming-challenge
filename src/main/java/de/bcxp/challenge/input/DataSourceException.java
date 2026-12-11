package de.bcxp.challenge.input;

/**
 * Signals that data could not be read from a data source or that it is invalid.
 *
 * <p>Unchecked, because a caller cannot recover from broken input data in a meaningful way.
 * The exception is meant to be propagated to the application entry point and logged there.
 */
public class DataSourceException extends RuntimeException
{

    /**
     * @param message the description of the problem
     */
    public DataSourceException(final String message)
    {
        super(message);
    }

    /**
     * @param message the description of the problem
     * @param cause   the underlying exception
     */
    public DataSourceException(final String message, final Throwable cause)
    {
        super(message, cause);
    }
}
