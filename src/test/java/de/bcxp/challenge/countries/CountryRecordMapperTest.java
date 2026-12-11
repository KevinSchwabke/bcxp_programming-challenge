package de.bcxp.challenge.countries;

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
 * Tests how {@link CountryRecordMapper} converts data records into country records and how it
 * reports invalid data.
 */
final class CountryRecordMapperTest
{

    private static final String NAME_COLUMN = "Name";
    private static final String POPULATION_COLUMN = "Population";
    private static final String AREA_COLUMN = "Area (km²)";
    private static final String MALTA = "Malta";

    private final CountryRecordMapper mapper = new CountryRecordMapper();

    /**
     * The source contains many more columns than needed. Only the three relevant ones are read,
     * all others are ignored.
     */
    @Test
    void mapsValidRecordAndIgnoresOtherColumns()
    {
        // given
        final DataRecord dataRecord = new DataRecord(1, Map.of(
                NAME_COLUMN, MALTA,
                "Capital", "Valletta",
                POPULATION_COLUMN, "516100",
                AREA_COLUMN, "316",
                "HDI", "0.895"));

        // when
        final CountryRecord countryRecord = mapper.map(dataRecord);

        // then
        assertEquals(new CountryRecord(MALTA, 516_100, 316), countryRecord);
    }

    /**
     * The population of Croatia is written in German format in the country data.
     */
    @Test
    void mapsPopulationInGermanFormat()
    {
        // given
        final DataRecord dataRecord = countryDataRecord(4, "Croatia", "4.036.355,00", "56594");

        // when
        final CountryRecord countryRecord = mapper.map(dataRecord);

        // then
        assertEquals(4_036_355L, countryRecord.population());
    }

    /**
     * A missing column is reported with the name of the column, so the source can be fixed.
     */
    @Test
    void rejectsMissingColumn()
    {
        // given
        final DataRecord dataRecord = new DataRecord(2, Map.of(
                NAME_COLUMN, MALTA,
                POPULATION_COLUMN, "516100"));

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> mapper.map(dataRecord));

        assertEquals(2, exception.recordNumber());
        assertEquals(Optional.of(AREA_COLUMN), exception.column());
    }

    /**
     * A population that is not a number is reported with record, column and value, and keeps
     * the original cause.
     */
    @Test
    void rejectsInvalidPopulation()
    {
        // given
        final DataRecord dataRecord = countryDataRecord(5, MALTA, "abc", "316");

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> mapper.map(dataRecord));

        assertEquals(5, exception.recordNumber());
        assertEquals(Optional.of(POPULATION_COLUMN), exception.column());
        assertInstanceOf(NumberFormatException.class, exception.getCause());
        assertTrue(exception.getMessage().contains("abc"),
                "Message should name the invalid value: " + exception.getMessage());
    }

    /**
     * There are no fractions of inhabitants, so a population with a non-zero fraction is
     * invalid.
     */
    @Test
    void rejectsPopulationWithFraction()
    {
        // given
        final DataRecord dataRecord = countryDataRecord(4, "Croatia", "4.036.355,50", "56594");

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> mapper.map(dataRecord));

        assertEquals(Optional.of(POPULATION_COLUMN), exception.column());
    }

    /**
     * An area in English format, with comma grouping and a decimal point, is rejected with the
     * column name.
     */
    @Test
    void rejectsInvalidArea()
    {
        // given
        final DataRecord dataRecord = countryDataRecord(6, MALTA, "516100", "83,855.5");

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> mapper.map(dataRecord));

        assertEquals(Optional.of(AREA_COLUMN), exception.column());
    }

    /**
     * An area of zero violates a domain rule of the country record. No single column is named
     * because the rule belongs to the record; the record number still locates the problem.
     */
    @Test
    void rejectsDomainRuleViolationWithRecordNumber()
    {
        // given
        final DataRecord dataRecord = countryDataRecord(3, MALTA, "516100", "0");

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
     * Creates a data record that contains exactly the three country columns read by the mapper.
     * The values are passed as strings, so tests can also use invalid values.
     *
     * @param recordNumber the position of the record in the source
     * @param name         the value of the name column
     * @param population   the value of the population column
     * @param area         the value of the area column
     * @return the data record
     */
    private static DataRecord countryDataRecord(final int recordNumber, final String name,
                                                final String population, final String area)
    {
        return new DataRecord(recordNumber, Map.of(
                NAME_COLUMN, name,
                POPULATION_COLUMN, population,
                AREA_COLUMN, area));
    }
}
