package com.msservices.geopolitik.functions.provinceMapFunctions;

import com.google.gson.Gson;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Province map of one country. Unlike loadMap, every instance keeps its own
 * colour ids, so opening a country map never overwrites the main map.
 */
public class provinceMap {

    // Must match loadMap so the ids in the JSON lists are computed the same way.
    private static final int COLOR_PRECISION = 32;

    private final Image image;
    private final int[] colorIds;
    private final int width;
    private final int height;
    private final Map<String, String> colorList = new HashMap<>();
    private final Map<String, Integer> provinceIds = new HashMap<>();
    private final Map<String, Image> highlightCache = new HashMap<>();

    public provinceMap(String imagePath, String colorListPath) {
        image = new Image(new File(imagePath).toURI().toString());
        width = (int) image.getWidth();
        height = (int) image.getHeight();
        colorIds = new int[width * height];
        loadColorIds();
        loadColorList(colorListPath);
    }

    public Image getImage() {
        return image;
    }

    // Same numbering as loadMap: colours are numbered in order of first appearance.
    private void loadColorIds() {
        PixelReader reader = image.getPixelReader();
        if (reader == null) return;

        Map<Integer, Integer> colorToId = new HashMap<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = reader.getArgb(x, y);
                int r = ((argb >> 16) & 0xFF) / COLOR_PRECISION * COLOR_PRECISION;
                int g = ((argb >> 8) & 0xFF) / COLOR_PRECISION * COLOR_PRECISION;
                int b = (argb & 0xFF) / COLOR_PRECISION * COLOR_PRECISION;
                int quantizedRgb = (r << 16) | (g << 8) | b;
                colorIds[y * width + x] = colorToId.computeIfAbsent(quantizedRgb, k -> colorToId.size() + 1);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void loadColorList(String colorListPath) {
        try {
            String json = Files.readString(Path.of(colorListPath), StandardCharsets.UTF_8);
            Map<String, Object> root = new Gson().fromJson(json, Map.class);
            List<Map<String, Object>> list = (List<Map<String, Object>>) root.get("list");
            for (Map<String, Object> entry : list) {
                int id = ((Number) entry.get("value")).intValue();
                String name = (String) entry.get("name");
                colorList.put(colorKey(id), name);
                provinceIds.put(name, id);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public int getColorId(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return 0;
        return colorIds[y * width + x];
    }

    /**
     * Returns the province at a point of the displayed image, or null outside any province.
     * The view may be scaled, so the point is converted to image pixels first.
     */
    public String getProvince(double viewX, double viewY, double viewWidth, double viewHeight) {
        if (viewWidth <= 0 || viewHeight <= 0) return null;
        int x = (int) (viewX * width / viewWidth);
        int y = (int) (viewY * height / viewHeight);
        return colorList.get(colorKey(getColorId(x, y)));
    }

    /**
     * Returns an overlay the size of the map where only the given province is painted
     * with the given ARGB colour, or null if the province is not on the map.
     */
    public Image getHighlight(String province, int argb) {
        Integer id = provinceIds.get(province);
        if (id == null) return null;
        return highlightCache.computeIfAbsent(province + "|" + argb, key -> {
            WritableImage overlay = new WritableImage(width, height);
            PixelWriter writer = overlay.getPixelWriter();
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (colorIds[y * width + x] == id) {
                        writer.setArgb(x, y, argb);
                    }
                }
            }
            return overlay;
        });
    }

    private static String colorKey(double colorId) {
        return String.format(Locale.US, "%.2f", colorId);
    }
}
