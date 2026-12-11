package com.msservices.geopolitik.functions;

import java.text.NumberFormat;
import java.util.Locale;

/** Formato numérico de la interfaz (separadores en español). */
public final class formatFunctions {
    private static final Locale SPANISH = Locale.forLanguageTag("es-ES");

    private formatFunctions() {
    }

    public static String formatNumber(Number value, int maximumFractionDigits) {
        NumberFormat format = NumberFormat.getNumberInstance(SPANISH);
        format.setMaximumFractionDigits(maximumFractionDigits);
        format.setMinimumFractionDigits(0);
        return format.format(value);
    }
}
