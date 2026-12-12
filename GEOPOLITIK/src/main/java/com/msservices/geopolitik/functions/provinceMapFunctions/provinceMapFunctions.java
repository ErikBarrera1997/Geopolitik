package com.msservices.geopolitik.functions.provinceMapFunctions;

import com.google.gson.Gson;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class provinceMapFunctions {

    private static final String MAPS_REGISTRY = "data/province_maps.json";

    private record ProvinceMapFiles(int country, String image, String list) {
    }

    private record Registry(List<ProvinceMapFiles> maps) {
    }

    private static Map<Integer, ProvinceMapFiles> mapFiles;
    private static final Map<Integer, provinceMap> MAP_CACHE = new HashMap<>();

    /** Returns the province map of a country, or null if it has none. */
    public static provinceMap getMap(int countryId) {
        ProvinceMapFiles files = getMapFiles().get(countryId);
        if (files == null) return null;
        return MAP_CACHE.computeIfAbsent(countryId, id -> new provinceMap(files.image(), files.list()));
    }

    // Countries with a map are listed in data/province_maps.json, written by tools/province-maps.
    private static Map<Integer, ProvinceMapFiles> getMapFiles() {
        if (mapFiles == null) {
            mapFiles = new HashMap<>();
            try (Reader reader = Files.newBufferedReader(Path.of(MAPS_REGISTRY), StandardCharsets.UTF_8)) {
                Registry registry = new Gson().fromJson(reader, Registry.class);
                if (registry != null && registry.maps() != null) {
                    registry.maps().forEach(files -> mapFiles.put(files.country(), files));
                }
            } catch (IOException e) {
                System.err.println("No se pudo leer " + MAPS_REGISTRY + ": " + e.getMessage());
            }
        }
        return mapFiles;
    }
}
