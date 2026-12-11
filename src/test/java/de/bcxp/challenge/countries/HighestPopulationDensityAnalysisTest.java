package de.bcxp.challenge.countries;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests how {@link HighestPopulationDensityAnalysis} finds the country with the highest
 * population density and how it handles invalid input.
 *
 * <p>Test data is created with {@link List#of}, so any attempt of the analysis to modify the
 * input list fails with an exception.
 */
final class HighestPopulationDensityAnalysisTest
{

    private static final String AUSTRIA = "Austria";
    private static final String BELGIUM = "Belgium";
    private static final String CROATIA = "Croatia";
    private static final String MALTA = "Malta";

    private final HighestPopulationDensityAnalysis analysis =
            new HighestPopulationDensityAnalysis();

    /**
     * The highest density is deliberately not on the first country, so returning the first
     * record is not enough to pass.
     */
    @Test
    void findsCountryWithHighestPopulationDensity()
    {
        // given
        final CountryRecord densityOf100 = new CountryRecord(AUSTRIA, 1_000, 10);
        final CountryRecord densityOf300 = new CountryRecord(BELGIUM, 3_000, 10);
        final CountryRecord densityOf200 = new CountryRecord(CROATIA, 2_000, 10);
        final List<CountryRecord> records = List.of(densityOf100, densityOf300, densityOf200);

        // when
        final CountryRecord result = analysis.analyze(records);

        // then
        assertEquals(densityOf300, result);
    }

    /**
     * On a tie, the first match in source order wins, so the result is deterministic. A lower
     * density comes first, so the test also fails if the last of the equal countries is
     * returned.
     */
    @Test
    void returnsFirstCountryOnTie()
    {
        // given
        final CountryRecord densityOf50 = new CountryRecord(AUSTRIA, 500, 10);
        final CountryRecord firstDensityOf100 = new CountryRecord(BELGIUM, 1_000, 10);
        final CountryRecord secondDensityOf100 = new CountryRecord(CROATIA, 2_000, 20);
        final List<CountryRecord> records = List.of(densityOf50, firstDensityOf100,
                secondDensityOf100);

        // when
        final CountryRecord result = analysis.analyze(records);

        // then
        assertEquals(firstDensityOf100, result);
    }

    /**
     * Boundary case: with a single country there is nothing to compare, the country itself is
     * the result.
     */
    @Test
    void returnsTheOnlyCountry()
    {
        // given
        final CountryRecord onlyCountry = new CountryRecord(MALTA, 516_100, 316);
        final List<CountryRecord> records = List.of(onlyCountry);

        // when
        final CountryRecord result = analysis.analyze(records);

        // then
        assertEquals(onlyCountry, result);
    }

    /**
     * There is no highest density without data. The program stops and logs this message, so it
     * must explain the reason.
     */
    @Test
    void rejectsEmptyListWithMeaningfulMessage()
    {
        // given
        final List<CountryRecord> records = List.of();

        // when / then
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> analysis.analyze(records));

        assertTrue(exception.getMessage().contains("no country records"),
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
        final List<CountryRecord> records = Arrays.asList(new CountryRecord(MALTA, 516_100, 316),
                null);

        // when / then
        final NullPointerException exception = assertThrows(NullPointerException.class,
                () -> analysis.analyze(records));

        assertTrue(exception.getMessage().contains("must not contain null"),
                "Message should name the reason: " + exception.getMessage());
    }
}
