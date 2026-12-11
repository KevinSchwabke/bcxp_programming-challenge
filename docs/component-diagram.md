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
```

- Solid arrow: uses. Dashed arrow: implements.
- `App` creates all concrete components and wires them; these creation dependencies are not
  drawn to keep the diagram readable.
- The business code in `weather` knows neither CSV nor the console. Only
  `WeatherRecordMapper` knows the column names of the weather data.
- Apache Commons CSV is used only by `CsvRecordReader`.
