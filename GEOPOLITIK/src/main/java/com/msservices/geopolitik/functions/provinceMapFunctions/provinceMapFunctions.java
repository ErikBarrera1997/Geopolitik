package com.msservices.geopolitik.functions.provinceMapFunctions;

import java.util.HashMap;
import java.util.Map;

public class provinceMapFunctions {

    private record ProvinceMapFiles(String imagePath, String colorListPath) {
    }

    // Countries that have a province map, by id_country. Only Iran for now.
    private static final Map<Integer, ProvinceMapFiles> MAP_FILES = Map.of(
            6, new ProvinceMapFiles("img/maps/provinces/iran.png", "data/iran_provinces_list.json")
    );

    private static final Map<Integer, provinceMap> MAP_CACHE = new HashMap<>();

    /** Returns the province map of a country, or null if it has none. */
    public static provinceMap getMap(int countryId) {
        ProvinceMapFiles files = MAP_FILES.get(countryId);
        if (files == null) return null;
        return MAP_CACHE.computeIfAbsent(countryId, id -> new provinceMap(files.imagePath(), files.colorListPath()));
    }
}
