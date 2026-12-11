package de.bcxp.challenge.weather;

/**
 * Weather data of a single day.
 *
 * @param day            the day of the month
 * @param maxTemperature the maximum temperature of the day
 * @param minTemperature the minimum temperature of the day, never above {@code maxTemperature}
 */
public record WeatherRecord(int day, int maxTemperature, int minTemperature)
{

    /**
     * @throws IllegalArgumentException if {@code maxTemperature} is below {@code minTemperature}
     */
    public WeatherRecord
    {
        if (maxTemperature < minTemperature)
        {
            throw new IllegalArgumentException(String.format(
                    "Maximum temperature %d is below minimum temperature %d on day %d",
                    maxTemperature, minTemperature, day));
        }
    }

    /**
     * Returns the difference between the maximum and the minimum temperature of the day.
     *
     * @return the temperature spread, never negative
     */
    public int temperatureSpread()
    {
        return maxTemperature - minTemperature;
    }
}
