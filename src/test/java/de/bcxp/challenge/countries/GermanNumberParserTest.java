package de.bcxp.challenge.countries;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests which number formats {@link GermanNumberParser} accepts and how it converts them.
 */
final class GermanNumberParserTest
{

    private static final String CROATIA_POPULATION = "4.036.355,00";
    private static final double TOLERANCE = 0.001;

    /**
     * The common case in the country data: a plain integer without separators.
     */
    @Test
    void parsesPlainWholeNumber()
    {
        // when
        final long number = GermanNumberParser.parseWholeNumber("8926000");

        // then
        assertEquals(8_926_000L, number);
    }

    /**
     * The population of Croatia in the country data: thousands dots and a zero fraction.
     */
    @Test
    void parsesGermanWholeNumberWithZeroFraction()
    {
        // when
        final long number = GermanNumberParser.parseWholeNumber(CROATIA_POPULATION);

        // then
        assertEquals(4_036_355L, number);
    }

    /**
     * Thousands dots without a fraction are valid as well.
     */
    @Test
    void parsesGermanWholeNumberWithoutFraction()
    {
        // when
        final long number = GermanNumberParser.parseWholeNumber("4.036.355");

        // then
        assertEquals(4_036_355L, number);
    }

    /**
     * There are no fractions of inhabitants. A non-zero fraction is rejected instead of being
     * rounded silently.
     */
    @Test
    void rejectsWholeNumberWithNonZeroFraction()
    {
        // when / then
        final NumberFormatException exception = assertThrows(NumberFormatException.class,
                () -> GermanNumberParser.parseWholeNumber("4.036.355,50"));

        assertTrue(exception.getMessage().contains("4.036.355,50"),
                "Message should name the value: " + exception.getMessage());
    }

    /**
     * A value beyond the range of long must not overflow into a wrong number.
     */
    @Test
    void rejectsWholeNumberTooLargeForLong()
    {
        // when / then
        assertThrows(NumberFormatException.class,
                () -> GermanNumberParser.parseWholeNumber("99999999999999999999"));
    }

    /**
     * The common case for areas: a plain integer without separators.
     */
    @Test
    void parsesPlainDecimalNumber()
    {
        // when
        final double number = GermanNumberParser.parseDecimalNumber("83855");

        // then
        assertEquals(83_855.0, number, TOLERANCE);
    }

    /**
     * Areas may be fractional; the comma is the decimal separator.
     */
    @Test
    void parsesGermanDecimalNumberWithFraction()
    {
        // when
        final double number = GermanNumberParser.parseDecimalNumber("83.855,5");

        // then
        assertEquals(83_855.5, number, TOLERANCE);
    }

    /**
     * In the German format, a dot separates thousands. {@code 83.855} is therefore
     * eighty-three thousand, not eighty-three with a fraction.
     */
    @Test
    void readsDotAsThousandsSeparator()
    {
        // when
        final double number = GermanNumberParser.parseDecimalNumber("83.855");

        // then
        assertEquals(83_855.0, number, TOLERANCE);
    }

    /**
     * Values in any other format are rejected instead of being guessed.
     *
     * @param value an invalid value
     */
    @ParameterizedTest
    @MethodSource("invalidFormats")
    void rejectsInvalidFormatAsWholeNumber(final String value)
    {
        // when / then
        assertThrows(NumberFormatException.class, () -> GermanNumberParser.parseWholeNumber(value));
    }

    /**
     * Values in any other format are rejected instead of being guessed.
     *
     * @param value an invalid value
     */
    @ParameterizedTest
    @MethodSource("invalidFormats")
    void rejectsInvalidFormatAsDecimalNumber(final String value)
    {
        // when / then
        assertThrows(NumberFormatException.class,
                () -> GermanNumberParser.parseDecimalNumber(value));
    }

    /**
     * A missing value is a programming error, not a data error.
     */
    @Test
    void rejectsNull()
    {
        // when / then
        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> GermanNumberParser.parseWholeNumber(null)),
                () -> assertThrows(NullPointerException.class,
                        () -> GermanNumberParser.parseDecimalNumber(null)));
    }

    /**
     * Provides values that are not numbers in the accepted German format: text, an empty value,
     * English grouping, misplaced thousands dots, a dot as decimal separator, a sign and a
     * trailing space.
     *
     * @return the invalid values
     */
    static Stream<String> invalidFormats()
    {
        return Stream.of("abc", "", "4,036,355", "4.03.6355", "1.2", "-5", "5 ");
    }
}
