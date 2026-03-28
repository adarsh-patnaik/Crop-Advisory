package com.cropadvisory.model;

import java.util.List;

public record Crop(
        String name,
        List<String> soilTypes,
        List<String> seasons,
        List<String> careTips,
        String wateringSchedule,
        List<String> fertilizers,
        List<String> pests,
        List<String> diseases
) {
}
