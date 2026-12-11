package de.bcxp.challenge.task;

import de.bcxp.challenge.analysis.Analysis;
import de.bcxp.challenge.input.DataSource;
import de.bcxp.challenge.input.DataSourceException;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Runs one analysis from the data source to the formatted result.
 *
 * <p>Every task follows the same flow: read all records, analyze them and format the result.
 * The parts that differ between tasks are passed in, so a new task is created by combining a
 * data source, an analysis and a formatter, without new code for the flow itself.
 *
 * @param <T> the type of the analyzed records
 * @param <R> the type of the analysis result
 */
public final class AnalysisTask<T, R>
{

    private final DataSource<T> dataSource;
    private final Analysis<T, R> analysis;
    private final Function<R, String> formatter;

    /**
     * @param dataSource the source of the records to analyze
     * @param analysis   the analysis that computes the result
     * @param formatter  converts the result into the text to present; must not return null
     * @throws NullPointerException if any argument is null
     */
    public AnalysisTask(final DataSource<T> dataSource, final Analysis<T, R> analysis,
                        final Function<R, String> formatter)
    {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
        this.analysis = Objects.requireNonNull(analysis, "analysis must not be null");
        this.formatter = Objects.requireNonNull(formatter, "formatter must not be null");
    }

    /**
     * Reads and analyzes the records and returns the formatted result.
     *
     * @return the formatted result, never null
     * @throws NullPointerException if the formatter returns null
     * @throws DataSourceException  if the records cannot be read
     * @throws RuntimeException     any exception thrown by the analysis, e.g. for empty data
     */
    public String run()
    {
        final List<T> records = dataSource.readAll();
        final R result = analysis.analyze(records);
        return Objects.requireNonNull(formatter.apply(result), "Formatter returned null");
    }
}
