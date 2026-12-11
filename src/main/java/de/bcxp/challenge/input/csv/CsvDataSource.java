package de.bcxp.challenge.input.csv;

import de.bcxp.challenge.input.DataRecord;
import de.bcxp.challenge.input.DataSource;
import de.bcxp.challenge.input.DataSourceException;
import de.bcxp.challenge.input.InvalidRecordException;
import de.bcxp.challenge.input.RecordMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Objects;

/**
 * Provides domain records from a CSV resource on the classpath.
 *
 * <p>Loads the resource, reads it with a {@link CsvRecordReader} and converts each record with
 * a {@link RecordMapper}. Which domain records are created is decided by the mapper alone.
 *
 * @param <T> the type of the provided domain records
 */
public final class CsvDataSource<T> implements DataSource<T>
{

    private final String resourceName;
    private final Charset charset;
    private final CsvRecordReader csvRecordReader;
    private final RecordMapper<T> mapper;

    /**
     * @param resourceName    the full classpath path of the CSV resource without leading slash,
     *                        e.g. {@code de/bcxp/challenge/weather.csv}
     * @param charset         the charset of the resource
     * @param csvRecordReader the reader that turns the CSV text into data records
     * @param mapper          the mapper that turns each data record into a domain record
     * @throws NullPointerException if any argument is null
     */
    public CsvDataSource(final String resourceName, final Charset charset,
                         final CsvRecordReader csvRecordReader, final RecordMapper<T> mapper)
    {
        this.resourceName = Objects.requireNonNull(resourceName, "resourceName must not be null");
        this.charset = Objects.requireNonNull(charset, "charset must not be null");
        this.csvRecordReader = Objects.requireNonNull(csvRecordReader,
                "csvRecordReader must not be null");
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
    }

    /**
     * Reads and maps all records of the CSV resource.
     *
     * @return the domain records in source order, never null and unmodifiable
     * @throws DataSourceException    if the resource does not exist or cannot be read
     * @throws InvalidRecordException if a record is invalid
     * @throws NullPointerException   if the mapper returns null for a record
     */
    @Override
    public List<T> readAll()
    {
        return readDataRecords().stream()
                .map(this::mapRecord)
                .toList();
    }

    /**
     * Opens the resource and reads its data records.
     *
     * @return the data records of the resource
     * @throws DataSourceException if the resource does not exist or cannot be read
     */
    private List<DataRecord> readDataRecords()
    {
        final InputStream inputStream = CsvDataSource.class.getClassLoader()
                .getResourceAsStream(resourceName);
        if (inputStream == null)
        {
            throw new DataSourceException("CSV resource not found on classpath: " + resourceName);
        }
        try (Reader reader = new InputStreamReader(inputStream, charset))
        {
            return csvRecordReader.read(reader);
        }
        catch (final IOException exception)
        {
            throw new DataSourceException("Failed to close CSV resource: " + resourceName,
                    exception);
        }
    }

    /**
     * Maps a single data record and makes sure the mapper does not return null.
     *
     * @param dataRecord the record to map
     * @return the domain record, never null
     * @throws NullPointerException if the mapper returns null
     */
    private T mapRecord(final DataRecord dataRecord)
    {
        return Objects.requireNonNull(mapper.map(dataRecord), () -> String.format(
                "Mapper returned null for record %d of %s", dataRecord.recordNumber(),
                resourceName));
    }
}
