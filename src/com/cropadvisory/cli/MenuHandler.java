package com.cropadvisory.cli;

import com.cropadvisory.model.Crop;
import com.cropadvisory.service.CropService;
import com.cropadvisory.service.ReportService;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public final class MenuHandler {
    private final CropService cropService;
    private final ReportService reportService;
    private final Scanner scanner;

    public MenuHandler(CropService cropService, ReportService reportService) {
        this.cropService = cropService;
        this.reportService = reportService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;
        printWelcome();

        while (running) {
            printMenu();
            String choice = prompt("Select an option: ");

            switch (choice) {
                case "1" -> handleListAllCrops();
                case "2" -> handleFilterCrops();
                case "3" -> handleCropDetails();
                case "4" -> handleFertilizerGuide();
                case "5" -> handlePestAndDiseaseAlerts();
                case "6" -> {
                    running = false;
                    System.out.println("Thank you for using Crop Advisory CLI Tool.");
                }
                default -> System.out.println("Invalid menu option. Please choose a number from 1 to 6.");
            }
        }
    }

    private void printWelcome() {
        System.out.println("==============================================");
        System.out.println(" Crop Advisory CLI Tool");
        System.out.println(" Offline farming assistant for crop decisions");
        System.out.println("==============================================");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. List all available crops");
        System.out.println("2. Filter crops by soil type and season");
        System.out.println("3. View full advisory for a crop");
        System.out.println("4. View fertilizer recommendations");
        System.out.println("5. View pest and disease alerts");
        System.out.println("6. Exit");
    }

    private void handleListAllCrops() {
        List<Crop> crops = cropService.getAllCrops();
        System.out.println();
        System.out.println("Available crops (" + crops.size() + "):");
        for (int index = 0; index < crops.size(); index++) {
            System.out.printf("%d. %s%n", index + 1, crops.get(index).name());
        }
    }

    private void handleFilterCrops() {
        System.out.println();
        System.out.println("Available soil types: " + String.join(", ", cropService.getAvailableSoilTypes()));
        System.out.println("Available seasons: " + String.join(", ", cropService.getAvailableSeasons()));

        String soilType = prompt("Enter soil type (press Enter to skip): ");
        String season = prompt("Enter season (press Enter to skip): ");

        List<Crop> matches = cropService.filterCrops(soilType, season);
        System.out.println();
        System.out.println("Matching crops found: " + matches.size());
        if (matches.isEmpty()) {
            System.out.println("No crops matched the selected filters.");
            return;
        }

        for (int index = 0; index < matches.size(); index++) {
            Crop crop = matches.get(index);
            System.out.printf("%d. %s | Soils: %s | Seasons: %s%n",
                    index + 1,
                    crop.name(),
                    String.join(", ", crop.soilTypes()),
                    String.join(", ", crop.seasons()));
        }

        if (confirmExport()) {
            exportCrops(matches, "Filter Results");
        }
    }

    private void handleCropDetails() {
        String cropName = prompt("Enter crop name: ");
        Crop crop = cropService.findCropByName(cropName);

        if (crop == null) {
            System.out.println("Unknown crop name. Use Option 1 to view all available crops and try again.");
            return;
        }

        printCropDetails(crop);
        if (confirmExport()) {
            exportCrop(crop);
        }
    }

    private void handleFertilizerGuide() {
        String cropName = prompt("Enter crop name for fertilizer guidance: ");
        Crop crop = cropService.findCropByName(cropName);

        if (crop == null) {
            System.out.println("Unknown crop name. Use Option 1 to view all available crops and try again.");
            return;
        }

        System.out.println();
        System.out.println("Fertilizer guidance for " + crop.name() + ":");
        for (String item : crop.fertilizers()) {
            System.out.println("- " + item);
        }

        if (confirmExport()) {
            exportCrop(crop);
        }
    }

    private void handlePestAndDiseaseAlerts() {
        String cropName = prompt("Enter crop name for pest and disease alerts: ");
        Crop crop = cropService.findCropByName(cropName);

        if (crop == null) {
            System.out.println("Unknown crop name. Use Option 1 to view all available crops and try again.");
            return;
        }

        System.out.println();
        System.out.println("Pests for " + crop.name() + ": " + String.join(", ", crop.pests()));
        System.out.println("Diseases for " + crop.name() + ": " + String.join(", ", crop.diseases()));

        if (confirmExport()) {
            exportCrop(crop);
        }
    }

    private void printCropDetails(Crop crop) {
        System.out.println();
        System.out.println("Crop Name: " + crop.name());
        System.out.println("Suitable Soils: " + String.join(", ", crop.soilTypes()));
        System.out.println("Suitable Seasons: " + String.join(", ", crop.seasons()));
        System.out.println("Care Tips:");
        for (String tip : crop.careTips()) {
            System.out.println("- " + tip);
        }
        System.out.println("Watering Schedule: " + crop.wateringSchedule());
        System.out.println("Fertilizers:");
        for (String fertilizer : crop.fertilizers()) {
            System.out.println("- " + fertilizer);
        }
        System.out.println("Pests: " + String.join(", ", crop.pests()));
        System.out.println("Diseases: " + String.join(", ", crop.diseases()));
    }

    private boolean confirmExport() {
        String response = prompt("Export this advisory to a report? (y/n): ");
        return "y".equalsIgnoreCase(response.trim());
    }

    private void exportCrop(Crop crop) {
        try {
            String path = reportService.exportCropReport(crop).toString();
            System.out.println("Report saved to: " + path);
        } catch (IOException exception) {
            System.out.println("Unable to export report: " + exception.getMessage());
        }
    }

    private void exportCrops(List<Crop> crops, String reportTitle) {
        try {
            String path = reportService.exportFilteredResultsReport(crops, reportTitle).toString();
            System.out.println("Report saved to: " + path);
        } catch (IOException exception) {
            System.out.println("Unable to export report: " + exception.getMessage());
        }
    }

    private String prompt(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}
