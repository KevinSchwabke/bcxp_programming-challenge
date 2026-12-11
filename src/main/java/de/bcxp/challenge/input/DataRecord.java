package de.bcxp.challenge.input;

import java.util.Map;
import java.util.Objects;

/**
 * A single flat record read from a data source, with its values accessible by column name.
 *
 * <p>The record is independent of the source format: a CSV line, a flat JSON object or a
 * database row can all be represented this way. It is immutable; the given values are copied.
 *
 * @param recordNumber the position of the record in the source, starting at 1; used in error
 *                     messages to locate the record
 * @param values       the values of the record by column name; neither keys nor values may be
 *                     null
 */
public record DataRecord(int recordNumber, Map<String, String> values)
{

    /**
     * @throws NullPointerException if {@code values} is null or contains null keys or values
     */
    public DataRecord
    {
        Objects.requireNonNull(values, "values must not be null");
        values = Map.copyOf(values);
    }

    /**
     * Returns the value of the given column.
     *
     * @param column the column name
     * @return the value of the column, never null
     * @throws NullPointerException   if {@code column} is null
     * @throws InvalidRecordException if the record has no such column
     */
    public String value(final String column)
    {
        Objects.requireNonNull(column, "column must not be null");
        final String value = values.get(column);
        if (value == null)
        {
            throw new InvalidRecordException(recordNumber, column,
                    String.format("Record %d has no column '%s'", recordNumber, column));
        }
        return value;
    }
}
