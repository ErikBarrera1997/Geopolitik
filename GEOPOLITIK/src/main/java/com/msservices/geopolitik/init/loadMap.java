package com.msservices.geopolitik.init;

import com.msservices.geopolitik.Match;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class loadMap {

    private static double[] mapColors;
    private static int[] mapRgb;
    private static int mapWidth;
    private static int mapHeight;
    private static final int MAX_NEIGHBOR_COLOR_DIFFERENCE = 8;

    public static int getMapWidth() { return mapWidth; }
    public static int getMapHeight() { return mapHeight; }

    public static void loadMapFromMatch(ImageView imageView){
        Match match = loadMatch.getMatch();
        if (match != null) {
            createMap(imageView, match.getMapStringPath());
        }
    }

    public static void createMap(ImageView imageView, String pathMap){
        if (imageView == null || pathMap == null) return;
        Image image = new Image(new File(pathMap).toURI().toString());
        imageView.setImage(image);
        loadMapColors(image);
    }

    private static final int COLOR_PRECISION = 32;

    //Creates a map colors representation of the map.
    private static void loadMapColors(Image image){
        int width = (int) image.getWidth();
        int height = (int) image.getHeight();
        mapColors = new double[width * height];
        mapRgb = new int[width * height];
        mapWidth = width;
        mapHeight = height;
        PixelReader reader = image.getPixelReader();

        Map<Integer, Integer> colorToId = new HashMap<>();
        AtomicInteger nextId = new AtomicInteger(1);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = reader.getArgb(x, y);
                mapRgb[y * width + x] = argb & 0x00FFFFFF;
                int r = ((argb >> 16) & 0xFF) / COLOR_PRECISION * COLOR_PRECISION;
                int g = ((argb >> 8) & 0xFF) / COLOR_PRECISION * COLOR_PRECISION;
                int b = (argb & 0xFF) / COLOR_PRECISION * COLOR_PRECISION;
                int quantizedRgb = (r << 16) | (g << 8) | b;
                int id = colorToId.computeIfAbsent(quantizedRgb, k -> nextId.getAndIncrement());
                mapColors[y * width + x] = id;
            }
        }
    }

    public static CountryOutline createCountryOutline(int x, int y) {
        if (mapRgb == null || x < 0 || x >= mapWidth || y < 0 || y >= mapHeight) return null;

        int pixelCount = mapWidth * mapHeight;
        int[] queue = new int[pixelCount];
        boolean[] region = new boolean[pixelCount];
        int head = 0;
        int tail = 0;
        int start = y * mapWidth + x;
        region[start] = true;
        queue[tail++] = start;

        while (head < tail) {
            int current = queue[head++];
            int currentX = current % mapWidth;
            int currentY = current / mapWidth;

            for (int offsetY = -1; offsetY <= 1; offsetY++) {
                for (int offsetX = -1; offsetX <= 1; offsetX++) {
                    if (offsetX == 0 && offsetY == 0) continue;

                    int neighborX = currentX + offsetX;
                    int neighborY = currentY + offsetY;
                    if (neighborX < 0 || neighborX >= mapWidth || neighborY < 0 || neighborY >= mapHeight) {
                        continue;
                    }

                    int neighbor = neighborY * mapWidth + neighborX;
                    if (!region[neighbor] && hasSimilarColor(mapRgb[current], mapRgb[neighbor])) {
                        region[neighbor] = true;
                        queue[tail++] = neighbor;
                    }
                }
            }
        }

        WritableImage outline = new WritableImage(mapWidth, mapHeight);
        PixelWriter writer = outline.getPixelWriter();
        Color outlineColor = Color.rgb(255, 255, 255, 0.95);
        for (int index = 0; index < tail; index++) {
            int pixel = queue[index];
            if (region[pixel] && isRegionBoundaryPixel(region, pixel)) {
                writer.setColor(pixel % mapWidth, pixel / mapWidth, outlineColor);
            }
        }
        return new CountryOutline(outline, region);
    }

    private static boolean hasSimilarColor(int first, int second) {
        return Math.abs(((first >> 16) & 0xFF) - ((second >> 16) & 0xFF)) <= MAX_NEIGHBOR_COLOR_DIFFERENCE
                && Math.abs(((first >> 8) & 0xFF) - ((second >> 8) & 0xFF)) <= MAX_NEIGHBOR_COLOR_DIFFERENCE
                && Math.abs((first & 0xFF) - (second & 0xFF)) <= MAX_NEIGHBOR_COLOR_DIFFERENCE;
    }

    private static boolean isRegionBoundaryPixel(boolean[] region, int pixel) {
        int x = pixel % mapWidth;
        int y = pixel / mapWidth;

        for (int offsetY = -1; offsetY <= 1; offsetY++) {
            for (int offsetX = -1; offsetX <= 1; offsetX++) {
                if (offsetX == 0 && offsetY == 0) continue;

                int neighborX = x + offsetX;
                int neighborY = y + offsetY;
                if (neighborX < 0 || neighborX >= mapWidth || neighborY < 0 || neighborY >= mapHeight
                        || !region[neighborY * mapWidth + neighborX]) {
                    return true;
                }
            }
        }
        return false;
    }

    public static final class CountryOutline {
        private final Image image;
        private final boolean[] region;

        private CountryOutline(Image image, boolean[] region) {
            this.image = image;
            this.region = region;
        }

        public Image getImage() {
            return image;
        }

        public boolean contains(int x, int y) {
            return x >= 0 && x < mapWidth && y >= 0 && y < mapHeight
                    && region[y * mapWidth + x];
        }
    }

    public static double[] getMapColors() {
        return mapColors;
    }
}
