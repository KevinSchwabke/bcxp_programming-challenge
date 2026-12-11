package de.bcxp.challenge.weather;

import de.bcxp.challenge.input.DataRecord;
import de.bcxp.challenge.input.InvalidRecordException;
import de.bcxp.challenge.input.RecordMapper;

import java.util.Objects;

/**
 * Maps a data record of the weather data set to a {@link WeatherRecord}.
 *
 * <p>This is the only class that knows the column names of the weather data set. All other
 * columns of the source are ignored.
 */
public final class WeatherRecordMapper implements RecordMapper<WeatherRecord>
{

    private static final String DAY_COLUMN = "Day";
    private static final String MAX_TEMPERATURE_COLUMN = "MxT";
    private static final String MIN_TEMPERATURE_COLUMN = "MnT";

    /**
     * @param dataRecord the record to map
     * @return the weather record, never null
     * @throws NullPointerException   if {@code dataRecord} is null
     * @throws InvalidRecordException if a column is missing, a value is not an integer or the
     *                                maximum temperature is below the minimum temperature
     */
    @Override
    public WeatherRecord map(final DataRecord dataRecord)
    {
        Objects.requireNonNull(dataRecord, "dataRecord must not be null");
        final int day = parseInteger(dataRecord, DAY_COLUMN);
        final int maxTemperature = parseInteger(dataRecord, MAX_TEMPERATURE_COLUMN);
        final int minTemperature = parseInteger(dataRecord, MIN_TEMPERATURE_COLUMN);

        try
        {
            return new WeatherRecord(day, maxTemperature, minTemperature);
        }
        catch (final IllegalArgumentException exception)
        {
            throw new InvalidRecordException(dataRecord.recordNumber(),
                    String.format("Record %d is invalid: %s", dataRecord.recordNumber(),
                            exception.getMessage()),
                    exception);
        }
    }

    /**
     * Reads the value of a column and converts it into an integer.
     *
     * @param dataRecord the record to read from
     * @param column     the name of the column
     * @return the value of the column as integer
     * @throws InvalidRecordException if the column is missing or its value is not an integer
     */
    private static int parseInteger(final DataRecord dataRecord, final String column)
    {
        final String value = dataRecord.value(column);
        try
        {
            return Integer.parseInt(value);
        }
        catch (final NumberFormatException exception)
        {
            throw new InvalidRecordException(dataRecord.recordNumber(), column,
                    String.format("Record %d has an invalid value '%s' in column '%s', "
                                    + "expected an integer",
                            dataRecord.recordNumber(), value, column),
                    exception);
        }
    }
}
