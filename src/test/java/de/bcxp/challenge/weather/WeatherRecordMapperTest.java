package de.bcxp.challenge.weather;

import de.bcxp.challenge.input.DataRecord;
import de.bcxp.challenge.input.InvalidRecordException;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests how {@link WeatherRecordMapper} converts data records into weather records and how it
 * reports invalid data.
 */
final class WeatherRecordMapperTest
{

    private static final String DAY_COLUMN = "Day";
    private static final String MAX_TEMPERATURE_COLUMN = "MxT";
    private static final String MIN_TEMPERATURE_COLUMN = "MnT";

    private final WeatherRecordMapper mapper = new WeatherRecordMapper();

    /**
     * The source contains many more columns than needed. Only the three relevant ones are read,
     * all others are ignored.
     */
    @Test
    void mapsValidRecordAndIgnoresOtherColumns()
    {
        // given
        final DataRecord dataRecord = new DataRecord(1, Map.of(
                DAY_COLUMN, "1",
                MAX_TEMPERATURE_COLUMN, "88",
                MIN_TEMPERATURE_COLUMN, "59",
                "AvT", "74"));

        // when
        final WeatherRecord weatherRecord = mapper.map(dataRecord);

        // then
        assertEquals(new WeatherRecord(1, 88, 59), weatherRecord);
    }

    /**
     * A missing column is reported with the name of the column, so the source can be fixed.
     */
    @Test
    void rejectsMissingColumn()
    {
        // given
        final DataRecord dataRecord = new DataRecord(4, Map.of(
                DAY_COLUMN, "4",
                MAX_TEMPERATURE_COLUMN, "77"));

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> mapper.map(dataRecord));

        assertEquals(4, exception.recordNumber());
        assertEquals(Optional.of(MIN_TEMPERATURE_COLUMN), exception.column());
    }

    /**
     * A value that is not a number must not end in a generic NumberFormatException without
     * context. The exception names record, column and value and keeps the original cause.
     */
    @Test
    void rejectsNonNumericValue()
    {
        // given
        final DataRecord dataRecord = weatherDataRecord(5, "5", "abc", "59");

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> mapper.map(dataRecord));

        assertEquals(5, exception.recordNumber());
        assertEquals(Optional.of(MAX_TEMPERATURE_COLUMN), exception.column());
        assertInstanceOf(NumberFormatException.class, exception.getCause());
        assertTrue(exception.getMessage().contains("abc"),
                "Message should name the invalid value: " + exception.getMessage());
    }

    /**
     * Temperatures are whole numbers. A decimal value is rejected instead of being rounded
     * silently.
     */
    @Test
    void rejectsDecimalValue()
    {
        // given
        final DataRecord dataRecord = weatherDataRecord(6, "6", "88.5", "59");

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> mapper.map(dataRecord));

        assertEquals(Optional.of(MAX_TEMPERATURE_COLUMN), exception.column());
    }

    /**
     * The domain rule of the weather record is violated by the combination of two columns, so
     * no single column is named. The record number still locates the problem.
     */
    @Test
    void rejectsMaximumBelowMinimumWithRecordNumber()
    {
        // given
        final DataRecord dataRecord = weatherDataRecord(3, "3", "55", "77");

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> mapper.map(dataRecord));

        assertEquals(3, exception.recordNumber());
        assertEquals(Optional.empty(), exception.column());
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
    }

    /**
     * Passing no record at all is a programming error, not a data error.
     */
    @Test
    void rejectsNullDataRecord()
    {
        // when / then
        assertThrows(NullPointerException.class, () -> mapper.map(null));
    }

    /**
     * Creates a data record that contains exactly the three weather columns read by the mapper.
     * The values are passed as strings, so tests can also use invalid values.
     *
     * @param recordNumber   the position of the record in the source
     * @param day            the value of the day column
     * @param maxTemperature the value of the maximum temperature column
     * @param minTemperature the value of the minimum temperature column
     * @return the data record
     */
    private static DataRecord weatherDataRecord(final int recordNumber, final String day,
                                                final String maxTemperature,
                                                final String minTemperature)
    {
        return new DataRecord(recordNumber, Map.of(
                DAY_COLUMN, day,
                MAX_TEMPERATURE_COLUMN, maxTemperature,
                MIN_TEMPERATURE_COLUMN, minTemperature));
    }
}
