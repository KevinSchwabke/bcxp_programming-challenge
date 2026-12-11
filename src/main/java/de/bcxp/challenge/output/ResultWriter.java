package de.bcxp.challenge.output;

/**
 * Presents the result of an analysis, e.g. on the console, in a GUI or as a web response.
 *
 * <p>The result is already formatted as text. Implementations decide only where and how it is
 * shown, not how it is computed or formatted.
 */
public interface ResultWriter
{

    /**
     * Presents a single result.
     *
     * @param label the description of the result, e.g. {@code Day with smallest temperature spread}
     * @param value the formatted result value
     */
    void write(String label, String value);
}
