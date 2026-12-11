package de.bcxp.challenge.countries;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the population density calculation and the validation rules of {@link CountryRecord}.
 */
final class CountryRecordTest
{

    private static final String COUNTRY_NAME = "Malta";
    private static final double TOLERANCE = 0.001;

    /**
     * Uses the values of Malta from {@code countries.csv}, the expected answer of the
     * challenge.
     */
    @Test
    void populationDensityIsPopulationPerSquareKilometre()
    {
        // given
        final CountryRecord countryRecord = new CountryRecord(COUNTRY_NAME, 516_100, 316);

        // when
        final double density = countryRecord.populationDensity();

        // then
        assertEquals(1633.228, density, TOLERANCE);
    }

    /**
     * Areas can be fractional. The density must not be distorted by rounding the area.
     */
    @Test
    void populationDensityWorksWithFractionalArea()
    {
        // given
        final CountryRecord countryRecord = new CountryRecord(COUNTRY_NAME, 1_000, 2.5);

        // when
        final double density = countryRecord.populationDensity();

        // then
        assertEquals(400.0, density, TOLERANCE);
    }

    /**
     * Boundary case: a country without inhabitants is valid and has a density of zero.
     */
    @Test
    void populationDensityIsZeroWithoutInhabitants()
    {
        // given
        final CountryRecord countryRecord = new CountryRecord(COUNTRY_NAME, 0, 316);

        // when
        final double density = countryRecord.populationDensity();

        // then
        assertEquals(0.0, density, TOLERANCE);
    }

    /**
     * An area of zero would lead to a division by zero. The message names the country, so the
     * faulty record can be found.
     */
    @Test
    void rejectsZeroArea()
    {
        // when / then
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new CountryRecord(COUNTRY_NAME, 516_100, 0));

        assertTrue(exception.getMessage().contains(COUNTRY_NAME),
                "Message should name the country: " + exception.getMessage());
    }

    /**
     * A negative area is physically impossible and points to broken input data.
     */
    @Test
    void rejectsNegativeArea()
    {
        // when / then
        assertThrows(IllegalArgumentException.class,
                () -> new CountryRecord(COUNTRY_NAME, 516_100, -316));
    }

    /**
     * A negative population is impossible and points to broken input data.
     */
    @Test
    void rejectsNegativePopulation()
    {
        // when / then
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new CountryRecord(COUNTRY_NAME, -1, 316));

        assertTrue(exception.getMessage().contains(COUNTRY_NAME),
                "Message should name the country: " + exception.getMessage());
    }

    /**
     * The name is the result of the analysis. An empty name would print an empty answer.
     */
    @Test
    void rejectsBlankName()
    {
        // when / then
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new CountryRecord("", 516_100, 316)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new CountryRecord("   ", 516_100, 316)));
    }

    /**
     * A missing name is a programming error, not a data error.
     */
    @Test
    void rejectsNullName()
    {
        // when / then
        assertThrows(NullPointerException.class, () -> new CountryRecord(null, 516_100, 316));
    }
}
