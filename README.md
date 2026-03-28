# Crop Advisory CLI Tool

A Java-based offline command-line assistant for crop discovery, care guidance, fertilizer planning, and pest or disease awareness.

## Features

- List all available crops from a JSON knowledge base
- Filter crops by soil type and season with case-insensitive matching
- View complete crop advisory details
- Check fertilizer recommendations and dosage notes
- Review common pest and disease alerts
- Export formatted advisory reports to the `reports/` directory

## Project Structure

- `src/com/cropadvisory/cli` - console interaction and menu flow
- `src/com/cropadvisory/service` - business logic and report generation
- `src/com/cropadvisory/repository` - JSON loading and crop lookup
- `src/com/cropadvisory/model` - domain models
- `src/com/cropadvisory/util/json` - lightweight JSON parser
- `data/crops.json` - offline crop knowledge base
- `reports/` - generated advisory reports

## Requirements

- Java 17 or newer

## Compile

```powershell
javac -d out (Get-ChildItem -Path .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
```

## Run

```powershell
java -cp out com.cropadvisory.CropAdvisoryApplication
```

## Notes

- The app auto-creates the `reports/` directory when exporting.
- If `data/crops.json` is missing or malformed, the app shows a clear startup error and exits gracefully.
- Seed data includes 10 crops: Rice, Wheat, Maize, Cotton, Soybean, Mustard, Tomato, Groundnut, Sugarcane, and Chickpea.
