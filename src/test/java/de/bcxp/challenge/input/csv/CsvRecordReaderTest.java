package de.bcxp.challenge.input.csv;

import de.bcxp.challenge.input.DataRecord;
import de.bcxp.challenge.input.DataSourceException;
import de.bcxp.challenge.input.InvalidRecordException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests how {@link CsvRecordReader} turns CSV text into data records and how it reports
 * structural problems of the CSV data.
 */
final class CsvRecordReaderTest
{

    private static final String DAY_COLUMN = "Day";
    private static final String MAX_TEMPERATURE_COLUMN = "MxT";

    private final CsvRecordReader commaReader = new CsvRecordReader(',');

    /**
     * The normal case: every line after the header becomes a record, numbered from 1 without
     * counting the header.
     */
    @Test
    void readsRecordsByHeaderNames()
    {
        // given
        final StringReader csv = new StringReader("Day,MxT,MnT\n1,88,59\n2,79,63\n");

        // when
        final List<DataRecord> records = commaReader.read(csv);

        // then
        assertEquals(2, records.size());
        assertEquals(1, records.get(0).recordNumber());
        assertEquals("88", records.get(0).value(MAX_TEMPERATURE_COLUMN));
        assertEquals(2, records.get(1).recordNumber());
        assertEquals("2", records.get(1).value(DAY_COLUMN));
    }

    /**
     * Header names of the weather data contain spaces, e.g. {@code 1HrP TPcpn}. They must stay
     * usable as column names.
     */
    @Test
    void keepsInnerSpacesOfHeaderNames()
    {
        // given
        final StringReader csv = new StringReader("Day,1HrP TPcpn\n1,0\n");

        // when
        final List<DataRecord> records = commaReader.read(csv);

        // then
        assertEquals("0", records.get(0).value("1HrP TPcpn"));
    }

    /**
     * Data sets use different delimiters, e.g. the country data uses a semicolon.
     */
    @Test
    void usesConfiguredDelimiter()
    {
        // given
        final CsvRecordReader semicolonReader = new CsvRecordReader(';');
        final StringReader csv = new StringReader("Name;Population\nAustria;8926000\n");

        // when
        final List<DataRecord> records = semicolonReader.read(csv);

        // then
        assertEquals("8926000", records.get(0).value("Population"));
    }

    /**
     * Surrounding spaces are a matter of formatting, not of content. They are removed here, so
     * mappers can parse values strictly.
     */
    @Test
    void trimsHeaderNamesAndValues()
    {
        // given
        final StringReader csv = new StringReader("Day , MxT\n 1 , 88 \n");

        // when
        final List<DataRecord> records = commaReader.read(csv);

        // then
        assertEquals("1", records.get(0).value(DAY_COLUMN));
        assertEquals("88", records.get(0).value(MAX_TEMPERATURE_COLUMN));
    }

    /**
     * A header without data is valid CSV. Whether no data is an error is decided by the caller.
     */
    @Test
    void returnsEmptyListForHeaderOnly()
    {
        // given
        final StringReader csv = new StringReader("Day,MxT\n");

        // when
        final List<DataRecord> records = commaReader.read(csv);

        // then
        assertTrue(records.isEmpty());
    }

    /**
     * Empty lines, e.g. at the end of a file, carry no data and do not count as records.
     */
    @Test
    void skipsEmptyLines()
    {
        // given
        final StringReader csv = new StringReader("Day,MxT\n\n1,88\n\n");

        // when
        final List<DataRecord> records = commaReader.read(csv);

        // then
        assertEquals(1, records.size());
        assertEquals(1, records.get(0).recordNumber());
    }

    /**
     * Without a header there are no column names, so no record could be read by name.
     */
    @Test
    void rejectsEmptyInput()
    {
        // given
        final StringReader csv = new StringReader("");

        // when / then
        assertThrows(DataSourceException.class, () -> commaReader.read(csv));
    }

    /**
     * A record with fewer values than header columns cannot be assigned reliably. The problem
     * concerns the whole record, so no column is named.
     */
    @Test
    void rejectsRecordWithTooFewValues()
    {
        // given
        final StringReader csv = new StringReader("Day,MxT,MnT\n1,88,59\n2,79\n");

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> commaReader.read(csv));

        assertEquals(2, exception.recordNumber());
        assertEquals(Optional.empty(), exception.column());
    }

    /**
     * Additional values have no column name and would be lost silently.
     */
    @Test
    void rejectsRecordWithTooManyValues()
    {
        // given
        final StringReader csv = new StringReader("Day,MxT\n1,88,59\n");

        // when / then
        final InvalidRecordException exception = assertThrows(InvalidRecordException.class,
                () -> commaReader.read(csv));

        assertEquals(1, exception.recordNumber());
    }

    /**
     * With duplicate column names, one value would silently overwrite the other.
     */
    @Test
    void rejectsDuplicateHeaderNames()
    {
        // given
        final StringReader csv = new StringReader("Day,Day\n1,2\n");

        // when / then
        assertThrows(DataSourceException.class, () -> commaReader.read(csv));
    }

    /**
     * A failure of the underlying reader is reported as a data source problem and keeps the
     * original exception as cause.
     */
    @Test
    void reportsReadErrorWithCause()
    {
        // given
        final Reader failingReader = new FailingReader();

        // when / then
        final DataSourceException exception = assertThrows(DataSourceException.class,
                () -> commaReader.read(failingReader));

        assertInstanceOf(IOException.class, exception.getCause());
    }

    /**
     * Passing no reader at all is a programming error, not a data error.
     */
    @Test
    void rejectsNullReader()
    {
        // when / then
        assertThrows(NullPointerException.class, () -> commaReader.read(null));
    }

    /**
     * A reader that fails on every read, simulating an I/O error of the data source.
     */
    private static final class FailingReader extends Reader
    {

        /**
         * @throws IOException always
         */
        @Override
        public int read(final char[] buffer, final int offset, final int length) throws IOException
        {
            throw new IOException("Simulated read error");
        }

        /**
         * Does nothing, there is no resource to release.
         */
        @Override
        public void close()
        {
        }
    }
}
