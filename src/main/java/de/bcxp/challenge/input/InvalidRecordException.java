package de.bcxp.challenge.input;

import java.util.Objects;
import java.util.Optional;

/**
 * Signals that a single record of a data source is invalid.
 *
 * <p>Carries the record number, so the faulty record can be found in the source. If the problem
 * concerns a single column, e.g. a missing column or an invalid value, the column is named as
 * well. Problems that concern the record as a whole, e.g. a violated rule between two values,
 * have no column.
 */
public final class InvalidRecordException extends DataSourceException
{

    private final int recordNumber;
    private final String column;

    /**
     * Creates an exception for a problem in a single column.
     *
     * @param recordNumber the position of the faulty record in the source, starting at 1
     * @param column       the name of the affected column
     * @param message      the description of the problem
     * @throws NullPointerException if {@code column} is null
     */
    public InvalidRecordException(final int recordNumber, final String column, final String message)
    {
        super(message);
        this.recordNumber = recordNumber;
        this.column = Objects.requireNonNull(column, "column must not be null");
    }

    /**
     * Creates an exception for a problem in a single column, caused by another exception.
     *
     * @param recordNumber the position of the faulty record in the source, starting at 1
     * @param column       the name of the affected column
     * @param message      the description of the problem
     * @param cause        the underlying exception, e.g. a failed number conversion
     * @throws NullPointerException if {@code column} is null
     */
    public InvalidRecordException(final int recordNumber, final String column, final String message,
                                  final Throwable cause)
    {
        super(message, cause);
        this.recordNumber = recordNumber;
        this.column = Objects.requireNonNull(column, "column must not be null");
    }

    /**
     * Creates an exception for a problem that concerns the record as a whole.
     *
     * @param recordNumber the position of the faulty record in the source, starting at 1
     * @param message      the description of the problem
     */
    public InvalidRecordException(final int recordNumber, final String message)
    {
        super(message);
        this.recordNumber = recordNumber;
        this.column = null;
    }

    /**
     * Creates an exception for a problem that concerns the record as a whole, caused by another
     * exception.
     *
     * @param recordNumber the position of the faulty record in the source, starting at 1
     * @param message      the description of the problem
     * @param cause        the underlying exception, e.g. a violated domain rule
     */
    public InvalidRecordException(final int recordNumber, final String message,
                                  final Throwable cause)
    {
        super(message, cause);
        this.recordNumber = recordNumber;
        this.column = null;
    }

    /**
     * @return the position of the faulty record in the source, starting at 1
     */
    public int recordNumber()
    {
        return recordNumber;
    }

    /**
     * @return the name of the affected column, or empty if the problem concerns the whole record
     */
    public Optional<String> column()
    {
        return Optional.ofNullable(column);
    }
}
