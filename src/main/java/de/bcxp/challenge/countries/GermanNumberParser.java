package de.bcxp.challenge.countries;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Parses numbers in German format, as used in the country data.
 *
 * <p>Accepted are plain digit sequences ({@code 8926000}) and numbers with correctly grouped
 * thousands dots ({@code 4.036.355}), each optionally followed by a decimal comma and digits
 * ({@code 4.036.355,00}). Every other form is rejected, including English grouping
 * ({@code 4,036,355}), signs and surrounding spaces, so no value is guessed.
 */
final class GermanNumberParser
{

    private static final Pattern GERMAN_NUMBER =
            Pattern.compile("(\\d+|\\d{1,3}(\\.\\d{3})+)(,\\d+)?");

    /**
     * Not instantiable, the class only provides static methods.
     */
    private GermanNumberParser()
    {
    }

    /**
     * Parses a whole number. A fraction is allowed only if it is zero, e.g. {@code ,00}.
     *
     * @param value the text to parse
     * @return the parsed number
     * @throws NullPointerException  if {@code value} is null
     * @throws NumberFormatException if the value is not in German format, has a non-zero
     *                               fraction or exceeds the range of {@code long}
     */
    static long parseWholeNumber(final String value)
    {
        final BigDecimal number = parse(value);
        if (number.stripTrailingZeros().scale() > 0)
        {
            throw new NumberFormatException(String.format(
                    "'%s' is not a whole number, it has a non-zero fraction", value));
        }
        try
        {
            return number.longValueExact();
        }
        catch (final ArithmeticException exception)
        {
            throw new NumberFormatException(String.format(
                    "'%s' is too large for a whole number", value));
        }
    }

    /**
     * Parses a number that may have a fraction.
     *
     * @param value the text to parse
     * @return the parsed number
     * @throws NullPointerException  if {@code value} is null
     * @throws NumberFormatException if the value is not in German format
     */
    static double parseDecimalNumber(final String value)
    {
        return parse(value).doubleValue();
    }

    /**
     * Checks the format and converts the value into an exact decimal number.
     *
     * @param value the text to parse
     * @return the exact number
     * @throws NullPointerException  if {@code value} is null
     * @throws NumberFormatException if the value is not in German format
     */
    private static BigDecimal parse(final String value)
    {
        Objects.requireNonNull(value, "value must not be null");
        if (!GERMAN_NUMBER.matcher(value).matches())
        {
            throw new NumberFormatException(String.format(
                    "'%s' is not a number in German format, e.g. 4.036.355,00", value));
        }
        return new BigDecimal(value.replace(".", "").replace(',', '.'));
    }
}
