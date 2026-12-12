package com.msservices.geopolitik.functions;

import com.msservices.geopolitik.init.loadMatch;

import java.util.Locale;

import static com.msservices.geopolitik.init.loadMap.getMapColors;
import static com.msservices.geopolitik.init.loadMap.getMapWidth;

public class mapFunctions {

    public static double getColor(int x, int y){
        double[] colors = getMapColors();
        int width = getMapWidth();
        if (colors == null || width <= 0 || x < 0 || y < 0) return -1;
        int index = y * width + x;
        if (index >= colors.length) return -1;
        return (int) colors[index];
    }

    //Identifies the country by color code from the list
    public static String getCountryFromList(double color){
        String key = String.format(Locale.US, "%.2f", color);
        return loadMatch.getColorList().getOrDefault(key, "Desconocido");
    }

}
