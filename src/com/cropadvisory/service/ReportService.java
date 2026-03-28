package com.cropadvisory.service;

import com.cropadvisory.model.Crop;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class ReportService {
    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final DateTimeFormatter DISPLAY_STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Path reportsDirectory;

    public ReportService(Path reportsDirectory) {
        this.reportsDirectory = reportsDirectory;
    }

    public Path exportCropReport(Crop crop) throws IOException {
        Files.createDirectories(reportsDirectory);
        LocalDateTime now = LocalDateTime.now();
        String safeName = crop.name().replaceAll("[^A-Za-z0-9]+", "");
        Path reportFile = reportsDirectory.resolve("Report_" + safeName + "_" + FILE_STAMP.format(now) + ".txt");

        StringBuilder builder = new StringBuilder();
        builder.append("Crop Advisory Report").append(System.lineSeparator());
        builder.append("Generated: ").append(DISPLAY_STAMP.format(now)).append(System.lineSeparator());
        builder.append(System.lineSeparator());
        builder.append("Crop Name: ").append(crop.name()).append(System.lineSeparator());
        builder.append("Suitable Soils: ").append(String.join(", ", crop.soilTypes())).append(System.lineSeparator());
        builder.append("Suitable Seasons: ").append(String.join(", ", crop.seasons())).append(System.lineSeparator());
        builder.append("Care Tips:").append(System.lineSeparator());
        appendList(builder, crop.careTips());
        builder.append("Watering Schedule: ").append(crop.wateringSchedule()).append(System.lineSeparator());
        builder.append("Fertilizers:").append(System.lineSeparator());
        appendList(builder, crop.fertilizers());
        builder.append("Pests:").append(System.lineSeparator());
        appendList(builder, crop.pests());
        builder.append("Diseases:").append(System.lineSeparator());
        appendList(builder, crop.diseases());

        Files.writeString(reportFile, builder.toString(), StandardCharsets.UTF_8);
        return reportFile;
    }

    public Path exportFilteredResultsReport(List<Crop> crops, String reportTitle) throws IOException {
        Files.createDirectories(reportsDirectory);
        LocalDateTime now = LocalDateTime.now();
        Path reportFile = reportsDirectory.resolve("Report_FilterResults_" + FILE_STAMP.format(now) + ".txt");

        StringBuilder builder = new StringBuilder();
        builder.append(reportTitle).append(System.lineSeparator());
        builder.append("Generated: ").append(DISPLAY_STAMP.format(now)).append(System.lineSeparator());
        builder.append("Result Count: ").append(crops.size()).append(System.lineSeparator());
        builder.append(System.lineSeparator());

        for (Crop crop : crops) {
            builder.append("Crop Name: ").append(crop.name()).append(System.lineSeparator());
            builder.append("Suitable Soils: ").append(String.join(", ", crop.soilTypes())).append(System.lineSeparator());
            builder.append("Suitable Seasons: ").append(String.join(", ", crop.seasons())).append(System.lineSeparator());
            builder.append("Watering Schedule: ").append(crop.wateringSchedule()).append(System.lineSeparator());
            builder.append(System.lineSeparator());
        }

        Files.writeString(reportFile, builder.toString(), StandardCharsets.UTF_8);
        return reportFile;
    }

    private void appendList(StringBuilder builder, List<String> items) {
        for (String item : items) {
            builder.append("- ").append(item).append(System.lineSeparator());
        }
    }
}
