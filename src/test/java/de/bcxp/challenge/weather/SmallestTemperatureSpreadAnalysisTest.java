package de.bcxp.challenge.weather;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests how {@link SmallestTemperatureSpreadAnalysis} finds the day with the smallest temperature
 * spread and how it handles invalid input.
 *
 * <p>Test data is created with {@link List#of}, so any attempt of the analysis to modify the
 * input list fails with an exception.
 */
final class SmallestTemperatureSpreadAnalysisTest
{

    private final SmallestTemperatureSpreadAnalysis analysis = new SmallestTemperatureSpreadAnalysis();

    /**
     * The smallest spread is deliberately not on the first day, so returning the first record
     * is not enough to pass.
     */
    @Test
    void findsDayWithSmallestTemperatureSpread()
    {
        // given
        final WeatherRecord spreadOf29 = new WeatherRecord(1, 88, 59);
        final WeatherRecord spreadOf16 = new WeatherRecord(2, 79, 63);
        final WeatherRecord spreadOf22 = new WeatherRecord(3, 77, 55);
        final List<WeatherRecord> records = List.of(spreadOf29, spreadOf16, spreadOf22);

        // when
        final WeatherRecord result = analysis.analyze(records);

        // then
        assertEquals(spreadOf16, result);
    }

    /**
     * Decision #8: on a tie, the first match in source order wins, so the result is
     * deterministic.
     */
    @Test
    void returnsFirstDayOnTie()
    {
        // given
        final WeatherRecord spreadOf10 = new WeatherRecord(1, 80, 70);
        final WeatherRecord firstSpreadOf5 = new WeatherRecord(2, 75, 70);
        final WeatherRecord secondSpreadOf5 = new WeatherRecord(3, 65, 60);
        final List<WeatherRecord> records = List.of(spreadOf10, firstSpreadOf5, secondSpreadOf5);

        // when
        final WeatherRecord result = analysis.analyze(records);

        // then
        assertEquals(firstSpreadOf5, result);
    }

    /**
     * Boundary case: with a single day there is nothing to compare, the day itself is the
     * result.
     */
    @Test
    void returnsTheOnlyDay()
    {
        // given
        final WeatherRecord onlyDay = new WeatherRecord(1, 88, 59);
        final List<WeatherRecord> records = List.of(onlyDay);

        // when
        final WeatherRecord result = analysis.analyze(records);

        // then
        assertEquals(onlyDay, result);
    }

    /**
     * There is no smallest spread without data. Decision #7: the program stops and logs this
     * message, so it must explain the reason.
     */
    @Test
    void rejectsEmptyListWithMeaningfulMessage()
    {
        // given
        final List<WeatherRecord> records = List.of();

        // when / then
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> analysis.analyze(records));

        assertTrue(exception.getMessage().contains("no weather records"),
                "Message should name the reason: " + exception.getMessage());
    }

    /**
     * A missing list is a programming error and is rejected immediately.
     */
    @Test
    void rejectsNullList()
    {
        // when / then
        assertThrows(NullPointerException.class, () -> analysis.analyze(null));
    }

    /**
     * Another data source could deliver a null element. It is rejected at the boundary with a
     * clear message instead of failing somewhere inside the comparison.
     */
    @Test
    void rejectsNullElement()
    {
        // given
        final List<WeatherRecord> records = Arrays.asList(new WeatherRecord(1, 88, 59), null);

        // when / then
        final NullPointerException exception = assertThrows(NullPointerException.class,
                () -> analysis.analyze(records));

        assertTrue(exception.getMessage().contains("must not contain null"),
                "Message should name the reason: " + exception.getMessage());
    }
}
