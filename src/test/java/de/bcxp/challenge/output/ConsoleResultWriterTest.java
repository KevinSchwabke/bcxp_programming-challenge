package de.bcxp.challenge.output;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the output format of {@link ConsoleResultWriter}.
 *
 * <p>The writer prints to an in-memory stream, so the output can be checked without touching
 * {@link System#out}.
 */
final class ConsoleResultWriterTest
{

    private static final String LINE_SEPARATOR = System.lineSeparator();

    private final ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
    private final ConsoleResultWriter writer = new ConsoleResultWriter(
            new PrintStream(outputBuffer, true, StandardCharsets.UTF_8));

    /**
     * The normal case: label and value appear in one line, separated by a colon.
     */
    @Test
    void writesLabelAndValueInOneLine()
    {
        // when
        writer.write("Day with smallest temperature spread", "14");

        // then
        assertEquals("Day with smallest temperature spread: 14" + LINE_SEPARATOR, output());
    }

    /**
     * Several analyses write to the same writer. Every result must end with a line break, so
     * the results do not run together.
     */
    @Test
    void writesEachResultOnItsOwnLine()
    {
        // when
        writer.write("First result", "1");
        writer.write("Second result", "2");

        // then
        assertEquals("First result: 1" + LINE_SEPARATOR + "Second result: 2" + LINE_SEPARATOR,
                output());
    }

    /**
     * Label and value are both required. A missing one is a programming error and must not
     * print a line containing "null".
     */
    @Test
    void rejectsNullLabelAndValue()
    {
        // when / then
        assertAll(
                () -> assertThrows(NullPointerException.class, () -> writer.write(null, "14")),
                () -> assertThrows(NullPointerException.class, () -> writer.write("Label", null)));
    }

    /**
     * Without an output stream the writer cannot work, so it is rejected on construction.
     */
    @Test
    void rejectsNullPrintStream()
    {
        // when / then
        assertThrows(NullPointerException.class, () -> new ConsoleResultWriter(null));
    }

    /**
     * Returns everything written to the in-memory stream so far.
     *
     * @return the written text
     */
    private String output()
    {
        return outputBuffer.toString(StandardCharsets.UTF_8);
    }
}
