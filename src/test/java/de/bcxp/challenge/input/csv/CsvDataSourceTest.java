package de.bcxp.challenge.input.csv;

import de.bcxp.challenge.input.DataRecord;
import de.bcxp.challenge.input.DataSourceException;
import de.bcxp.challenge.input.InvalidRecordException;
import de.bcxp.challenge.input.RecordMapper;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests how {@link CsvDataSource} loads a CSV resource from the classpath, reads it and maps
 * each record.
 *
 * <p>The mappers are lambdas, so the tests do not depend on any domain data set.
 */
final class CsvDataSourceTest
{

    private static final String RESOURCE_FOLDER = "de/bcxp/challenge/input/csv/";
    private static final String THREE_DAYS_RESOURCE = RESOURCE_FOLDER + "three-days.csv";
    private static final String DAY_COLUMN = "Day";

    private final CsvRecordReader commaReader = new CsvRecordReader(',');

    /**
     * The normal case: all records are read and mapped, in the order of the source.
     */
    @Test
    void readsAndMapsAllRecordsInSourceOrder()
    {
        // given
        final CsvDataSource<String> dataSource = new CsvDataSource<>(THREE_DAYS_RESOURCE,
                StandardCharsets.US_ASCII, commaReader, dataRecord -> dataRecord.value(DAY_COLUMN));

        // when
        final List<String> days = dataSource.readAll();

        // then
        assertEquals(List.of("1", "2", "3"), days);
    }

    /**
     * Header names may contain non-ASCII characters, e.g. {@code km²} in the country data. They
     * are only found by name if the resource is decoded with the right charset.
     */
    @Test
    void decodesResourceWithConfiguredCharset()
    {
        // given
        final CsvDataSource<String> dataSource = new CsvDataSource<>(
                RESOURCE_FOLDER + "utf8-header.csv", StandardCharsets.UTF_8, commaReader,
                dataRecord -> dataRecord.value("Area (km²)"));

        // when
        final List<String> areas = dataSource.readAll();

        // then
        assertEquals(List.of("83855"), areas);
    }

    /**
     * A missing resource is reported with its name, so a wrong path is easy to spot.
     */
    @Test
    void rejectsMissingResource()
    {
        // given
        final CsvDataSource<String> dataSource = new CsvDataSource<>(
                RESOURCE_FOLDER + "missing.csv", StandardCharsets.US_ASCII, commaReader,
                dataRecord -> dataRecord.value(DAY_COLUMN));

        // when / then
        final DataSourceException exception = assertThrows(DataSourceException.class,
                dataSource::readAll);

        assertTrue(exception.getMessage().contains("missing.csv"),
                "Message should name the resource: " + exception.getMessage());
    }

    /**
     * Errors of the mapper reach the caller unchanged, so record number and column are kept.
     */
    @Test
    void propagatesMapperError()
    {
        // given
        final InvalidRecordException mapperError = new InvalidRecordException(1, DAY_COLUMN,
                "Simulated mapper error");
        final RecordMapper<String> failingMapper = dataRecord ->
        {
            throw mapperError;
        };
        final CsvDataSource<String> dataSource = new CsvDataSource<>(THREE_DAYS_RESOURCE,
                StandardCharsets.US_ASCII, commaReader, failingMapper);

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                dataSource::readAll);

        assertSame(mapperError, exception);
    }

    /**
     * A header without data is valid for the data source. Whether no data is an error is decided
     * by the analysis.
     */
    @Test
    void returnsEmptyListForHeaderOnly()
    {
        // given
        final CsvDataSource<String> dataSource = new CsvDataSource<>(
                RESOURCE_FOLDER + "header-only.csv", StandardCharsets.US_ASCII, commaReader,
                dataRecord -> dataRecord.value(DAY_COLUMN));

        // when
        final List<String> days = dataSource.readAll();

        // then
        assertTrue(days.isEmpty());
    }

    /**
     * A faulty mapper that returns null is detected here, with the record number, instead of
     * failing later at an unrelated place.
     */
    @Test
    void rejectsNullResultOfMapper()
    {
        // given
        final CsvDataSource<String> dataSource = new CsvDataSource<>(THREE_DAYS_RESOURCE,
                StandardCharsets.US_ASCII, commaReader, dataRecord -> null);

        // when / then
        final NullPointerException exception = assertThrows(NullPointerException.class,
                dataSource::readAll);

        assertTrue(exception.getMessage().contains("record 1"),
                "Message should name the record: " + exception.getMessage());
    }

    /**
     * All collaborators are required. Missing ones are rejected on construction, not on the
     * first read.
     */
    @Test
    void rejectsNullConstructorArguments()
    {
        // given
        final RecordMapper<DataRecord> mapper = dataRecord -> dataRecord;

        // when / then
        assertAll(
                () -> assertThrows(NullPointerException.class, () -> new CsvDataSource<>(
                        null, StandardCharsets.US_ASCII, commaReader, mapper)),
                () -> assertThrows(NullPointerException.class, () -> new CsvDataSource<>(
                        THREE_DAYS_RESOURCE, null, commaReader, mapper)),
                () -> assertThrows(NullPointerException.class, () -> new CsvDataSource<>(
                        THREE_DAYS_RESOURCE, StandardCharsets.US_ASCII, null, mapper)),
                () -> assertThrows(NullPointerException.class, () -> new CsvDataSource<>(
                        THREE_DAYS_RESOURCE, StandardCharsets.US_ASCII, commaReader, null)));
    }
}
