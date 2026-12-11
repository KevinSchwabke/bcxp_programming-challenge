package de.bcxp.challenge.countries;

import de.bcxp.challenge.analysis.Analysis;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Finds the country with the highest population density.
 *
 * <p>If several countries share the highest density, the first of them in list order is
 * returned.
 */
public final class HighestPopulationDensityAnalysis
        implements Analysis<CountryRecord, CountryRecord>
{

    /**
     * Returns the country record with the highest population density.
     *
     * @param records the country records to analyze, must not be empty
     * @return the record with the highest density; on a tie the first one in list order
     * @throws NullPointerException     if {@code records} is null or contains null
     * @throws IllegalArgumentException if {@code records} is empty
     */
    @Override
    public CountryRecord analyze(final List<CountryRecord> records)
    {
        Objects.requireNonNull(records, "records must not be null");
        if (records.stream().anyMatch(Objects::isNull))
        {
            throw new NullPointerException("records must not contain null elements");
        }
        if (records.isEmpty())
        {
            throw new IllegalArgumentException(
                    "Cannot determine the highest population density: no country records given");
        }

        return records.stream()
                .max(Comparator.comparingDouble(CountryRecord::populationDensity))
                .orElseThrow();
    }
}
