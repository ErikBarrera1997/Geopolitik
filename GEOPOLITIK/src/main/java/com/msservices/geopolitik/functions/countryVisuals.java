package com.msservices.geopolitik.functions;

/** Maps raw database values to the icon keys used by the shared icon set. */
public final class countryVisuals {

    private countryVisuals() {
    }

    public static String governmentIconKey(String government) {
        String value = government == null ? "" : government.toLowerCase();
        if (value.contains("república") || value.contains("republic")) return "republic";
        if (value.contains("monarquía") || value.contains("monarchy")) return "monarchy";
        if (value.contains("teocr")) return "teocracy";
        return "dictatorship";
    }
}
