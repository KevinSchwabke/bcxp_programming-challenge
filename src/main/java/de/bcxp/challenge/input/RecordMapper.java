package de.bcxp.challenge.input;

/**
 * Converts a format-independent {@link DataRecord} into a domain record.
 *
 * <p>The mapper is the only place that knows the column names of a data set. The domain logic
 * works with the mapped domain records and knows neither column names nor positions.
 *
 * @param <T> the type of the created domain records
 */
public interface RecordMapper<T>
{

    /**
     * Maps a single record.
     *
     * @param dataRecord the record to map
     * @return the domain record, never null
     * @throws InvalidRecordException if a column is missing or a value is invalid
     */
    T map(DataRecord dataRecord);
}
