package de.bcxp.challenge.task;

import de.bcxp.challenge.analysis.Analysis;
import de.bcxp.challenge.input.DataSource;
import de.bcxp.challenge.input.DataSourceException;
import de.bcxp.challenge.output.ResultWriter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the flow of {@link AnalysisTask} from the data source through the analysis and the
 * formatter to the result writer.
 *
 * <p>All collaborators are lambdas, so the tests check only the flow and do not depend on any
 * data format, domain or output channel.
 */
final class AnalysisTaskTest
{

    private static final String LABEL = "Smallest number";

    private final DataSource<Integer> dataSource = () -> List.of(3, 1, 2);
    private final Analysis<Integer, Integer> smallestNumber = Collections::min;
    private final Function<Integer, String> formatter = number -> "#" + number;
    private final List<String> writtenLines = new ArrayList<>();
    private final ResultWriter recordingWriter =
            (label, value) -> writtenLines.add(label + ": " + value);

    /**
     * The normal case: the result of the analysis is formatted and written with the label.
     */
    @Test
    void writesFormattedResultOfAnalysis()
    {
        // given
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(LABEL, dataSource,
                smallestNumber, formatter);

        // when
        task.run(recordingWriter);

        // then
        assertEquals(List.of("Smallest number: #1"), writtenLines);
    }

    /**
     * A failing data source stops the task. Nothing is written, so no partial or wrong result
     * can appear.
     */
    @Test
    void propagatesDataSourceErrorWithoutWriting()
    {
        // given
        final DataSourceException sourceError = new DataSourceException("Simulated source error");
        final DataSource<Integer> failingSource = () ->
        {
            throw sourceError;
        };
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(LABEL, failingSource,
                smallestNumber, formatter);

        // when / then
        final DataSourceException exception = assertThrows(DataSourceException.class,
                () -> task.run(recordingWriter));

        assertSame(sourceError, exception);
        assertTrue(writtenLines.isEmpty());
    }

    /**
     * A failing analysis stops the task as well, again without writing anything.
     */
    @Test
    void propagatesAnalysisErrorWithoutWriting()
    {
        // given
        final IllegalArgumentException analysisError =
                new IllegalArgumentException("Simulated analysis error");
        final Analysis<Integer, Integer> failingAnalysis = numbers ->
        {
            throw analysisError;
        };
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(LABEL, dataSource,
                failingAnalysis, formatter);

        // when / then
        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> task.run(recordingWriter));

        assertSame(analysisError, exception);
        assertTrue(writtenLines.isEmpty());
    }

    /**
     * A formatter that returns null is a programming error. It is reported with the label of
     * the task, so the faulty task can be identified, and nothing is written.
     */
    @Test
    void rejectsNullResultOfFormatter()
    {
        // given
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(LABEL, dataSource,
                smallestNumber, number -> null);

        // when / then
        final NullPointerException exception = assertThrows(NullPointerException.class,
                () -> task.run(recordingWriter));

        assertTrue(exception.getMessage().contains(LABEL),
                "Message should name the task: " + exception.getMessage());
        assertTrue(writtenLines.isEmpty());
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
                        () -> new AnalysisTask<>(null, dataSource, smallestNumber, formatter)),
                () -> assertThrows(NullPointerException.class,
                        () -> new AnalysisTask<>(LABEL, null, smallestNumber, formatter)),
                () -> assertThrows(NullPointerException.class,
                        () -> new AnalysisTask<>(LABEL, dataSource, null, formatter)),
                () -> assertThrows(NullPointerException.class,
                        () -> new AnalysisTask<>(LABEL, dataSource, smallestNumber, null)));
    }

    /**
     * Without a writer the result could not be presented, so the task does not start.
     */
    @Test
    void rejectsNullWriter()
    {
        // given
        final AnalysisTask<Integer, Integer> task = new AnalysisTask<>(LABEL, dataSource,
                smallestNumber, formatter);

        // when / then
        assertThrows(NullPointerException.class, () -> task.run(null));
    }
}
