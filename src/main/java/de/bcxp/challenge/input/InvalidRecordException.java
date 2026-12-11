package de.bcxp.challenge.input;

import java.util.Objects;

/**
 * Signals that a single record of a data source is invalid, e.g. because a column is missing.
 *
 * <p>Carries the record number and the column, so the faulty value can be found in the source.
 */
public final class InvalidRecordException extends DataSourceException
{

    private final int recordNumber;
    private final String column;

    /**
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
     * @return the position of the faulty record in the source, starting at 1
     */
    public int recordNumber()
    {
        return recordNumber;
    }

    /**
     * @return the name of the affected column
     */
    public String column()
    {
        return column;
    }
}
