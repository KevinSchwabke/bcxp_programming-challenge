package de.bcxp.challenge;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Integration test of the whole application, from the real resource files to the console
 * output.
 *
 * <p>{@link System#out} is redirected to an in-memory stream during each test and restored
 * afterwards.
 */
final class AppTest
{

    private final ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
    private PrintStream originalOut;

    /**
     * Redirects the console output into the buffer.
     */
    @BeforeEach
    void redirectConsoleOutput()
    {
        originalOut = System.out;
        System.setOut(new PrintStream(outputBuffer, true, StandardCharsets.UTF_8));
    }

    /**
     * Restores the original console output, so other tests are not affected.
     */
    @AfterEach
    void restoreConsoleOutput()
    {
        System.setOut(originalOut);
    }

    /**
     * Reads the real {@code weather.csv}, maps and analyzes it and prints the expected answer
     * of the challenge as first line.
     */
    @Test
    void printsDayWithSmallestTemperatureSpreadOfWeatherData()
    {
        // when
        App.main();

        // then
        final String firstLine = output().lines().findFirst().orElse("");
        assertEquals("Day with smallest temperature spread: 14", firstLine);
    }

    /**
     * Returns everything printed to the console so far.
     *
     * @return the printed text
     */
    private String output()
    {
        return outputBuffer.toString(StandardCharsets.UTF_8);
    }
}
