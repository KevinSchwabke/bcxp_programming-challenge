package de.bcxp.challenge.countries;

import de.bcxp.challenge.input.DataRecord;
import de.bcxp.challenge.input.InvalidRecordException;
import de.bcxp.challenge.input.RecordMapper;

import java.util.Objects;

/**
 * Maps a data record of the country data set to a {@link CountryRecord}.
 *
 * <p>This is the only class that knows the column names of the country data set and that the
 * numbers in these columns are written in German format. All other columns of the source are
 * ignored.
 */
public final class CountryRecordMapper implements RecordMapper<CountryRecord>
{

    private static final String NAME_COLUMN = "Name";
    private static final String POPULATION_COLUMN = "Population";
    private static final String AREA_COLUMN = "Area (km²)";

    /**
     * @param dataRecord the record to map
     * @return the country record, never null
     * @throws NullPointerException   if {@code dataRecord} is null
     * @throws InvalidRecordException if a column is missing, a number is invalid or a domain
     *                                rule of the country record is violated
     */
    @Override
    public CountryRecord map(final DataRecord dataRecord)
    {
        Objects.requireNonNull(dataRecord, "dataRecord must not be null");
        final String name = dataRecord.value(NAME_COLUMN);
        final long population = parseWholeNumber(dataRecord, POPULATION_COLUMN);
        final double area = parseDecimalNumber(dataRecord, AREA_COLUMN);

        try
        {
            return new CountryRecord(name, population, area);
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
     * Reads the value of a column and converts it into a whole number in German format.
     *
     * @param dataRecord the record to read from
     * @param column     the name of the column
     * @return the value of the column as whole number
     * @throws InvalidRecordException if the column is missing or its value is invalid
     */
    private static long parseWholeNumber(final DataRecord dataRecord, final String column)
    {
        final String value = dataRecord.value(column);
        try
        {
            return GermanNumberParser.parseWholeNumber(value);
        }
        catch (final NumberFormatException exception)
        {
            throw invalidNumber(dataRecord, column, value, exception);
        }
    }

    /**
     * Reads the value of a column and converts it into a decimal number in German format.
     *
     * @param dataRecord the record to read from
     * @param column     the name of the column
     * @return the value of the column as decimal number
     * @throws InvalidRecordException if the column is missing or its value is invalid
     */
    private static double parseDecimalNumber(final DataRecord dataRecord, final String column)
    {
        final String value = dataRecord.value(column);
        try
        {
            return GermanNumberParser.parseDecimalNumber(value);
        }
        catch (final NumberFormatException exception)
        {
            throw invalidNumber(dataRecord, column, value, exception);
        }
    }

    /**
     * Creates the exception for a value that is not a valid number.
     *
     * @param dataRecord the record containing the value
     * @param column     the name of the column
     * @param value      the invalid value
     * @param cause      the exception of the number parser
     * @return the exception to throw
     */
    private static InvalidRecordException invalidNumber(final DataRecord dataRecord,
                                                        final String column, final String value,
                                                        final NumberFormatException cause)
    {
        return new InvalidRecordException(dataRecord.recordNumber(), column,
                String.format("Record %d has an invalid value '%s' in column '%s': %s",
                        dataRecord.recordNumber(), value, column, cause.getMessage()),
                cause);
    }
}
