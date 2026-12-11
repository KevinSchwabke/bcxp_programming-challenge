package de.bcxp.challenge.weather;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the temperature spread calculation and the validation rule of {@link WeatherRecord}.
 */
final class WeatherRecordTest
{

    /**
     * Uses the values of day 14 from {@code weather.csv}, the expected answer of the challenge.
     */
    @Test
    void temperatureSpreadIsDifferenceBetweenMaximumAndMinimum()
    {
        // given
        final WeatherRecord weatherRecord = new WeatherRecord(14, 61, 59);

        // when
        final int spread = weatherRecord.temperatureSpread();

        // then
        assertEquals(2, spread);
    }

    /**
     * Boundary case: equal temperatures are valid and result in the smallest possible spread.
     */
    @Test
    void temperatureSpreadIsZeroWhenMaximumEqualsMinimum()
    {
        // given
        final WeatherRecord weatherRecord = new WeatherRecord(1, 70, 70);

        // when
        final int spread = weatherRecord.temperatureSpread();

        // then
        assertEquals(0, spread);
    }

    /**
     * Guards against sign errors, e.g. when the data uses degrees Celsius in winter.
     */
    @Test
    void temperatureSpreadWorksWithNegativeTemperatures()
    {
        // given
        final WeatherRecord weatherRecord = new WeatherRecord(1, -2, -10);

        // when
        final int spread = weatherRecord.temperatureSpread();

        // then
        assertEquals(8, spread);
    }

    /**
     * Invalid data must not enter the domain. The message names the day so that the faulty
     * record can be found in the source data.
     */
    @Test
    void rejectsMaximumBelowMinimum()
    {
        // when / then
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new WeatherRecord(3, 55, 77));

        assertTrue(exception.getMessage().contains("day 3"),
                "Message should name the affected day: " + exception.getMessage());
    }
}
