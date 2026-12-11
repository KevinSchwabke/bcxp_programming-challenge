package de.bcxp.challenge.input;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the column access of {@link DataRecord} and that it cannot be changed after creation.
 */
final class DataRecordTest
{

    private static final String DAY_COLUMN = "Day";
    private static final String MAX_TEMPERATURE_COLUMN = "MxT";

    /**
     * The normal case: a mapper reads a value by its column name.
     */
    @Test
    void returnsValueOfExistingColumn()
    {
        // given
        final DataRecord dataRecord = new DataRecord(1,
                Map.of(DAY_COLUMN, "1", MAX_TEMPERATURE_COLUMN, "88"));

        // when
        final String value = dataRecord.value(MAX_TEMPERATURE_COLUMN);

        // then
        assertEquals("88", value);
    }

    /**
     * A missing column stops the program. Record number and column name are needed to find the
     * problem in the source data.
     */
    @Test
    void rejectsMissingColumnWithRecordNumberAndColumnName()
    {
        // given
        final DataRecord dataRecord = new DataRecord(7, Map.of(DAY_COLUMN, "7"));

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> dataRecord.value(MAX_TEMPERATURE_COLUMN));

        assertEquals(7, exception.recordNumber());
        assertEquals(Optional.of(MAX_TEMPERATURE_COLUMN), exception.column());
        assertTrue(exception.getMessage().contains("7")
                        && exception.getMessage().contains(MAX_TEMPERATURE_COLUMN),
                "Message should name record number and column: " + exception.getMessage());
    }

    /**
     * Asking for a null column is a programming error, not a data error.
     */
    @Test
    void rejectsNullColumnName()
    {
        // given
        final DataRecord dataRecord = new DataRecord(1, Map.of(DAY_COLUMN, "1"));

        // when / then
        assertThrows(NullPointerException.class, () -> dataRecord.value(null));
    }

    /**
     * A record without values cannot be created.
     */
    @Test
    void rejectsNullValues()
    {
        // when / then
        assertThrows(NullPointerException.class, () -> new DataRecord(1, null));
    }

    /**
     * The record keeps its own copy of the values. Without the copy, the creator could still
     * change the record after handing it over.
     */
    @Test
    void isNotAffectedByLaterChangesToTheGivenMap()
    {
        // given
        final Map<String, String> values = new HashMap<>();
        values.put(MAX_TEMPERATURE_COLUMN, "88");
        final DataRecord dataRecord = new DataRecord(1, values);

        // when
        values.put(MAX_TEMPERATURE_COLUMN, "99");

        // then
        assertEquals("88", dataRecord.value(MAX_TEMPERATURE_COLUMN));
    }
}
