package com.cropadvisory;

import com.cropadvisory.cli.MenuHandler;
import com.cropadvisory.repository.CropRepository;
import com.cropadvisory.service.CropService;
import com.cropadvisory.service.ReportService;

import java.nio.file.Path;

public final class CropAdvisoryApplication {
    private CropAdvisoryApplication() {
    }

    public static void main(String[] args) {
        Path projectRoot = Path.of("").toAbsolutePath();
        Path dataFile = projectRoot.resolve("data").resolve("crops.json");
        Path reportsDirectory = projectRoot.resolve("reports");

        try {
            CropRepository cropRepository = new CropRepository(dataFile);
            CropService cropService = new CropService(cropRepository);
            ReportService reportService = new ReportService(reportsDirectory);
            MenuHandler menuHandler = new MenuHandler(cropService, reportService);
            menuHandler.start();
        } catch (Exception exception) {
            System.out.println("Unable to start Crop Advisory CLI Tool.");
            System.out.println(exception.getMessage());
        }
    }
}
