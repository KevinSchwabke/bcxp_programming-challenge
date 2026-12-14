package de.bcxp.challenge;

import de.bcxp.challenge.countries.CountryRecord;
import de.bcxp.challenge.countries.CountryRecordMapper;
import de.bcxp.challenge.countries.HighestPopulationDensityAnalysis;
import de.bcxp.challenge.input.DataSource;
import de.bcxp.challenge.input.csv.CsvDataSource;
import de.bcxp.challenge.input.csv.CsvRecordReader;
import de.bcxp.challenge.output.ConsoleResultWriter;
import de.bcxp.challenge.output.ResultWriter;
import de.bcxp.challenge.task.AnalysisTask;
import de.bcxp.challenge.weather.SmallestTemperatureSpreadAnalysis;
import de.bcxp.challenge.weather.WeatherRecord;
import de.bcxp.challenge.weather.WeatherRecordMapper;

import java.nio.charset.StandardCharsets;

/**
 * Entry point and composition root of the application.
 *
 * <p>Creates all components, wires them into analysis tasks and prints their results. This is
 * the only class that knows the concrete implementations; it contains no business logic itself.
 */
public final class App
{

    private static final System.Logger LOGGER = System.getLogger(App.class.getName());

    private static final int EXIT_CODE_FAILURE = 1;

    private static final String WEATHER_RESOURCE = "de/bcxp/challenge/weather.csv";
    private static final String COUNTRIES_RESOURCE = "de/bcxp/challenge/countries.csv";

    /**
     * Not instantiable, the class only provides static entry points.
     */
    private App()
    {
    }

    /**
     * Runs all analyses and prints their results to the console.
     *
     * <p>If an analysis fails, the error is logged and the program exits with code 1. No
     * further analysis runs after a failure.
     *
     * @param args the command line arguments; not used
     */
    public static void main(final String... args)
    {
        try
        {
            // Preparation: wire data sources, analyses and output
            final ResultWriter resultWriter = new ConsoleResultWriter(System.out);
            final AnalysisTask<WeatherRecord, WeatherRecord> weatherTask = createWeatherTask();
            final AnalysisTask<CountryRecord, CountryRecord> countriesTask = createCountriesTask();

            // Weather: day with the smallest temperature spread
            final String dayWithSmallestTempSpread = weatherTask.run();
            resultWriter.write("Day with smallest temperature spread", dayWithSmallestTempSpread);

            // Countries: country with the highest population density
            final String countryWithHighestPopulationDensity = countriesTask.run();
            resultWriter.write("Country with highest population density", countryWithHighestPopulationDensity);
        }
        catch (final RuntimeException exception)
        {
            LOGGER.log(System.Logger.Level.ERROR, "Analysis failed: " + exception.getMessage(),
                    exception);
            System.exit(EXIT_CODE_FAILURE);
        }
    }

    /**
     * Creates the task that finds the day with the smallest temperature spread in the weather
     * data.
     *
     * @return the weather task, formatting its result as the day number
     */
    private static AnalysisTask<WeatherRecord, WeatherRecord> createWeatherTask()
    {
        final DataSource<WeatherRecord> weatherData = new CsvDataSource<>(WEATHER_RESOURCE,
                StandardCharsets.US_ASCII, new CsvRecordReader(','), new WeatherRecordMapper());
        return new AnalysisTask<>(weatherData, new SmallestTemperatureSpreadAnalysis(),
                weatherRecord -> String.valueOf(weatherRecord.day()));
    }

    /**
     * Creates the task that finds the country with the highest population density in the
     * country data.
     *
     * @return the countries task, formatting its result as the country name
     */
    private static AnalysisTask<CountryRecord, CountryRecord> createCountriesTask()
    {
        final DataSource<CountryRecord> countryData = new CsvDataSource<>(COUNTRIES_RESOURCE,
                StandardCharsets.UTF_8, new CsvRecordReader(';'), new CountryRecordMapper());
        return new AnalysisTask<>(countryData, new HighestPopulationDensityAnalysis(),
                CountryRecord::name);
    }
}
