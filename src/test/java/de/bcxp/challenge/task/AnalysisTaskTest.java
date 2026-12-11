package de.bcxp.challenge.task;

import de.bcxp.challenge.analysis.Analysis;
import de.bcxp.challenge.input.DataSource;
import de.bcxp.challenge.input.DataSourceException;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the flow of {@link AnalysisTask} from the data source through the analysis to the
 * formatted result.
 *
 * <p>All collaborators are lambdas, so the tests check only the flow and do not depend on any
 * data format or domain.
 */
final class AnalysisTaskTest
{

    private final DataSource<Integer> dataSource = () -> List.of(3, 1, 2);
    private final Analysis<Integer, Integer> smallestNumber = Collections::min;
    private final Function<Integer, String> formatter = number -> "#" + number;

    /**
     * The normal case: the result of the analysis is formatted and returned.
     */
    @Test
    void returnsFormattedResultOfAnalysis()
    {
        // given
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(dataSource, smallestNumber,
                formatter);

        // when
        final String result = task.run();

        // then
        assertEquals("#1", result);
    }

    /**
     * A failing data source stops the task. The original exception reaches the caller
     * unchanged.
     */
    @Test
    void propagatesDataSourceError()
    {
        // given
        final DataSourceException sourceError = new DataSourceException("Simulated source error");
        final DataSource<Integer> failingSource = () ->
        {
            throw sourceError;
        };
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(failingSource,
                smallestNumber, formatter);

        // when / then
        final DataSourceException exception = assertThrows(DataSourceException.class, task::run);

        assertSame(sourceError, exception);
    }

    /**
     * A failing analysis stops the task as well, again with the original exception.
     */
    @Test
    void propagatesAnalysisError()
    {
        // given
        final IllegalArgumentException analysisError =
                new IllegalArgumentException("Simulated analysis error");
        final Analysis<Integer, Integer> failingAnalysis = numbers ->
        {
            throw analysisError;
        };
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(dataSource,
                failingAnalysis, formatter);

        // when / then
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                task::run);

        assertSame(analysisError, exception);
    }

    /**
     * A formatter that returns null is a programming error. It is reported right here with a
     * clear message instead of passing null on to the output.
     */
    @Test
    void rejectsNullResultOfFormatter()
    {
        // given
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(dataSource, smallestNumber,
                number -> null);

        // when / then
        final NullPointerException exception = assertThrows(NullPointerException.class,
                task::run);

        assertTrue(exception.getMessage().contains("Formatter returned null"),
                "Message should name the reason: " + exception.getMessage());
    }

    /**
     * All parts of the task are required. Missing ones are rejected on construction, not when
     * the task runs.
     */
    @Test
    void rejectsNullConstructorArguments()
    {
        // when / then
        assertAll(
                () -> assertThrows(NullPointerException.class,
                        () -> new AnalysisTask<>(null, smallestNumber, formatter)),
                () -> assertThrows(NullPointerException.class,
                        () -> new AnalysisTask<>(dataSource, null, formatter)),
                () -> assertThrows(NullPointerException.class,
                        () -> new AnalysisTask<>(dataSource, smallestNumber, null)));
    }
}
