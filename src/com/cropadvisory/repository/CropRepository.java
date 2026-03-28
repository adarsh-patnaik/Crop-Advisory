package com.cropadvisory.repository;

import com.cropadvisory.model.Crop;
import com.cropadvisory.util.json.JsonParseException;
import com.cropadvisory.util.json.SimpleJsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CropRepository {
    private final List<Crop> crops;

    public CropRepository(Path dataFile) {
        this.crops = loadCrops(dataFile);
    }

    public List<Crop> findAll() {
        return List.copyOf(crops);
    }

    public Crop findByName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }

        return crops.stream()
                .filter(crop -> crop.name().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElse(null);
    }

    private List<Crop> loadCrops(Path dataFile) {
        if (!Files.exists(dataFile)) {
            throw new IllegalStateException("Missing crops.json. Expected file at: " + dataFile);
        }

        try {
            String json = Files.readString(dataFile, StandardCharsets.UTF_8);
            Object parsed = new SimpleJsonParser().parse(json);
            if (!(parsed instanceof List<?> items)) {
                throw new IllegalStateException("Malformed JSON: root element must be an array of crop objects.");
            }

            List<Crop> loadedCrops = new ArrayList<>();
            for (Object item : items) {
                if (!(item instanceof Map<?, ?> rawMap)) {
                    throw new IllegalStateException("Malformed JSON: each crop entry must be an object.");
                }
                loadedCrops.add(toCrop(rawMap));
            }

            loadedCrops.sort(Comparator.comparing(Crop::name));
            return loadedCrops;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read crops.json. " + exception.getMessage(), exception);
        } catch (JsonParseException exception) {
            throw new IllegalStateException("Malformed JSON: " + exception.getMessage(), exception);
        }
    }

    private Crop toCrop(Map<?, ?> rawMap) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
            values.put(String.valueOf(entry.getKey()), entry.getValue());
        }

        return new Crop(
                getRequiredString(values, "name"),
                getRequiredStringList(values, "soilTypes"),
                getRequiredStringList(values, "seasons"),
                getRequiredStringList(values, "careTips"),
                getRequiredString(values, "wateringSchedule"),
                getRequiredStringList(values, "fertilizers"),
                getRequiredStringList(values, "pests"),
                getRequiredStringList(values, "diseases")
        );
    }

    private String getRequiredString(Map<String, Object> values, String key) {
        Object value = values.get(key);
        if (value instanceof String text && !text.isBlank()) {
            return text;
        }
        throw new IllegalStateException("Malformed JSON: field '" + key + "' is missing or invalid.");
    }

    private List<String> getRequiredStringList(Map<String, Object> values, String key) {
        Object value = values.get(key);
        if (!(value instanceof List<?> rawList) || rawList.isEmpty()) {
            throw new IllegalStateException("Malformed JSON: field '" + key + "' is missing or invalid.");
        }

        List<String> result = new ArrayList<>();
        for (Object item : rawList) {
            if (!(item instanceof String text) || text.isBlank()) {
                throw new IllegalStateException("Malformed JSON: field '" + key + "' contains an invalid item.");
            }
            result.add(text);
        }
        return List.copyOf(result);
    }
}
