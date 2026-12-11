package de.bcxp.challenge.output;

import java.io.PrintStream;
import java.util.Objects;

/**
 * Writes each result as one line in the form {@code <label>: <value>} to a print stream,
 * usually {@link System#out}.
 */
public final class ConsoleResultWriter implements ResultWriter
{

    private final PrintStream out;

    /**
     * @param out the stream to write to
     * @throws NullPointerException if {@code out} is null
     */
    public ConsoleResultWriter(final PrintStream out)
    {
        this.out = Objects.requireNonNull(out, "out must not be null");
    }

    /**
     * @throws NullPointerException if {@code label} or {@code value} is null
     */
    @Override
    public void write(final String label, final String value)
    {
        Objects.requireNonNull(label, "label must not be null");
        Objects.requireNonNull(value, "value must not be null");
        out.printf("%s: %s%n", label, value);
    }
}
