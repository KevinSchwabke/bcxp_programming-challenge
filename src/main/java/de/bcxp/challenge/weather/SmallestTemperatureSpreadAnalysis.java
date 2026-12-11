package de.bcxp.challenge.weather;

import de.bcxp.challenge.analysis.Analysis;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Finds the day with the smallest temperature spread.
 *
 * <p>If several days share the smallest spread, the first of them in list order is returned.
 */
public final class SmallestTemperatureSpreadAnalysis implements Analysis<WeatherRecord, WeatherRecord>
{

    /**
     * Returns the weather record with the smallest temperature spread.
     *
     * @param records the weather records to analyze, must not be empty
     * @return the record with the smallest spread; on a tie the first one in list order
     * @throws NullPointerException     if {@code records} is null or contains null
     * @throws IllegalArgumentException if {@code records} is empty
     */
    @Override
    public WeatherRecord analyze(final List<WeatherRecord> records)
    {
        Objects.requireNonNull(records, "records must not be null");
        if (records.stream().anyMatch(Objects::isNull))
        {
            throw new NullPointerException("records must not contain null elements");
        }
        if (records.isEmpty())
        {
            throw new IllegalArgumentException(
                    "Cannot determine the smallest temperature spread: no weather records given");
        }

        return records.stream()
                .min(Comparator.comparingInt(WeatherRecord::temperatureSpread))
                .orElseThrow();
    }
}
