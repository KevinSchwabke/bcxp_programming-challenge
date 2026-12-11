package de.bcxp.challenge.countries;

import java.util.Objects;

/**
 * Population and area of a single country.
 *
 * @param name       the name of the country, never blank
 * @param population the number of inhabitants, never negative
 * @param area       the area in square kilometres, always positive
 */
public record CountryRecord(String name, long population, double area)
{

    /**
     * @throws NullPointerException     if {@code name} is null
     * @throws IllegalArgumentException if {@code name} is blank, {@code population} is negative
     *                                  or {@code area} is not positive
     */
    public CountryRecord
    {
        Objects.requireNonNull(name, "name must not be null");
        if (name.isBlank())
        {
            throw new IllegalArgumentException("Country name must not be blank");
        }
        if (population < 0)
        {
            throw new IllegalArgumentException(String.format(
                    "Population of %s must not be negative, but was %d", name, population));
        }
        if (area <= 0)
        {
            throw new IllegalArgumentException(String.format(
                    "Area of %s must be positive, but was %s", name, area));
        }
    }

    /**
     * Returns the number of inhabitants per square kilometre.
     *
     * @return the population density, never negative
     */
    public double populationDensity()
    {
        return population / area;
    }
}
