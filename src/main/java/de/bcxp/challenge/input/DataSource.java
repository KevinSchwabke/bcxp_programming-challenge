package de.bcxp.challenge.input;

import java.util.List;

/**
 * Provides domain records from a data source, e.g. a CSV file, a JSON file or a web service.
 *
 * <p>Callers work with domain records only and do not know the format or location of the
 * source. Replacing the source means providing another implementation of this interface.
 *
 * @param <T> the type of the provided domain records
 */
public interface DataSource<T>
{

    /**
     * Reads all records of the source.
     *
     * @return all records in source order, never null
     * @throws DataSourceException if the source cannot be read or contains invalid data
     */
    List<T> readAll();
}
