package com.cropadvisory.service;

import com.cropadvisory.model.Crop;
import com.cropadvisory.repository.CropRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class CropService {
    private final CropRepository cropRepository;

    public CropService(CropRepository cropRepository) {
        this.cropRepository = cropRepository;
    }

    public List<Crop> getAllCrops() {
        return cropRepository.findAll();
    }

    public Crop findCropByName(String name) {
        return cropRepository.findByName(name);
    }

    public List<Crop> filterCrops(String soilType, String season) {
        String normalizedSoil = normalize(soilType);
        String normalizedSeason = normalize(season);

        return cropRepository.findAll().stream()
                .filter(crop -> normalizedSoil.isEmpty() || crop.soilTypes().stream()
                        .map(this::normalize)
                        .anyMatch(normalizedSoil::equals))
                .filter(crop -> normalizedSeason.isEmpty() || crop.seasons().stream()
                        .map(this::normalize)
                        .anyMatch(normalizedSeason::equals))
                .toList();
    }

    public List<String> getAvailableSoilTypes() {
        return cropRepository.findAll().stream()
                .flatMap(crop -> crop.soilTypes().stream())
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    public List<String> getAvailableSeasons() {
        return cropRepository.findAll().stream()
                .flatMap(crop -> crop.seasons().stream())
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
