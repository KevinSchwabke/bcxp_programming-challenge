package de.bcxp.challenge.input.csv;

import de.bcxp.challenge.input.DataRecord;
import de.bcxp.challenge.input.DataSourceException;
import de.bcxp.challenge.input.InvalidRecordException;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reads CSV text with a header line into format-independent {@link DataRecord}s.
 *
 * <p>The first line defines the column names. Header names and values are trimmed, empty lines
 * are skipped. Records are numbered from 1, the header line is not counted.
 *
 * <p>This is the only class that uses Apache Commons CSV, so the CSV library can be replaced
 * without affecting other classes.
 */
public final class CsvRecordReader
{

    private final CSVFormat format;

    /**
     * @param delimiter the character that separates the values of a line, e.g. {@code ','}
     */
    public CsvRecordReader(final char delimiter)
    {
        this.format = CSVFormat.DEFAULT.builder()
                .setDelimiter(delimiter)
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .setIgnoreEmptyLines(true)
                .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW)
                .get();
    }

    /**
     * Reads all records from the given CSV text. The reader is read completely and closed.
     *
     * @param reader the CSV text, starting with the header line
     * @return the records in source order, never null
     * @throws NullPointerException   if {@code reader} is null
     * @throws DataSourceException    if the text cannot be read, has no header or an invalid
     *                                header
     * @throws InvalidRecordException if a record has more or fewer values than the header
     */
    public List<DataRecord> read(final Reader reader)
    {
        Objects.requireNonNull(reader, "reader must not be null");
        try (CSVParser parser = CSVParser.parse(reader, format))
        {
            if (parser.getHeaderNames().isEmpty())
            {
                throw new DataSourceException("CSV data has no header line");
            }
            return toDataRecords(parser);
        }
        catch (final IOException | UncheckedIOException exception)
        {
            throw new DataSourceException("Failed to read CSV data", exception);
        }
        catch (final IllegalArgumentException exception)
        {
            throw new DataSourceException("Invalid CSV header: " + exception.getMessage(),
                    exception);
        }
    }

    /**
     * Converts all records of the parser into data records and checks that each record has
     * exactly one value per header column.
     *
     * @param parser the parser positioned after the header line
     * @return the data records, numbered from 1
     * @throws InvalidRecordException if a record has more or fewer values than the header
     */
    private static List<DataRecord> toDataRecords(final CSVParser parser)
    {
        final int columnCount = parser.getHeaderNames().size();
        final List<DataRecord> dataRecords = new ArrayList<>();
        int recordNumber = 0;
        for (final CSVRecord csvRecord : parser)
        {
            recordNumber++;
            if (csvRecord.size() != columnCount)
            {
                throw new InvalidRecordException(recordNumber, String.format(
                        "Record %d has %d values, but the header defines %d columns",
                        recordNumber, csvRecord.size(), columnCount));
            }
            dataRecords.add(new DataRecord(recordNumber, csvRecord.toMap()));
        }
        return List.copyOf(dataRecords);
    }
}
