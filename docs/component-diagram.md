# Component diagram

The application follows a ports-and-adapters structure. Business code depends only on the
ports; the adapters connect the ports to concrete technologies.

```mermaid
flowchart TB
    App["App<br/>composition root"]

    subgraph flow["task"]
        AnalysisTask
    end

    subgraph business["weather · business code"]
        WeatherRecordMapper
        SmallestTemperatureSpreadAnalysis
        WeatherRecord
    end

    subgraph countries["countries · business code"]
        CountryRecordMapper
        HighestPopulationDensityAnalysis
        CountryRecord
        GermanNumberParser
    end

    subgraph ports["Ports · input, analysis, output"]
        DataSource["«interface»<br/>DataSource"]
        RecordMapper["«interface»<br/>RecordMapper"]
        Analysis["«interface»<br/>Analysis"]
        ResultWriter["«interface»<br/>ResultWriter"]
    end

    subgraph adapters["Adapters · input.csv, output"]
        CsvDataSource
        CsvRecordReader
        ConsoleResultWriter
    end

    CommonsCsv[("Apache Commons CSV")]

    App --> AnalysisTask
    App --> ResultWriter
    AnalysisTask --> DataSource
    AnalysisTask --> Analysis

    CsvDataSource -. implements .-> DataSource
    CsvDataSource --> CsvRecordReader
    CsvDataSource --> RecordMapper
    CsvRecordReader --> CommonsCsv
    ConsoleResultWriter -. implements .-> ResultWriter

    WeatherRecordMapper -. implements .-> RecordMapper
    SmallestTemperatureSpreadAnalysis -. implements .-> Analysis
    WeatherRecordMapper --> WeatherRecord
    SmallestTemperatureSpreadAnalysis --> WeatherRecord

    CountryRecordMapper -. implements .-> RecordMapper
    HighestPopulationDensityAnalysis -. implements .-> Analysis
    CountryRecordMapper --> GermanNumberParser
    CountryRecordMapper --> CountryRecord
    HighestPopulationDensityAnalysis --> CountryRecord
```

- Solid arrow: uses. Dashed arrow: implements.
- `App` creates all concrete components and wires them; these creation dependencies are not
  drawn to keep the diagram readable.
- The business code in `weather` and `countries` knows neither CSV nor the console. Only the
  mappers know the column names of their data set; only `CountryRecordMapper` knows that the
  country numbers are written in German format.
- Both subtasks reuse the same ports, adapters and `AnalysisTask`. Adding `countries` did not
  change any class of `weather`.
- Apache Commons CSV is used only by `CsvRecordReader`.
