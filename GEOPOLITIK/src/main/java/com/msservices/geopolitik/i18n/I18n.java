package com.msservices.geopolitik.i18n;

import javafx.fxml.FXMLLoader;

import java.net.URL;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

/** Utilidades de idioma y formato para la interfaz del juego. */
public final class I18n {
    private static final Locale LOCALE = Locale.forLanguageTag("es-ES");
    private static final ResourceBundle MESSAGES = ResourceBundle.getBundle(
            "com.msservices.geopolitik.i18n.messages", LOCALE);

    private I18n() {
    }

    public static FXMLLoader loader(URL location) {
        FXMLLoader loader = new FXMLLoader(location);
        loader.setResources(MESSAGES);
        return loader;
    }

    public static String text(String key) {
        return MESSAGES.getString(key);
    }

    public static String format(String key, Object... arguments) {
        return MessageFormat.format(text(key), arguments);
    }

    public static String formatNumber(Number value, int maximumFractionDigits) {
        NumberFormat format = NumberFormat.getNumberInstance(LOCALE);
        format.setMaximumFractionDigits(maximumFractionDigits);
        format.setMinimumFractionDigits(0);
        return format.format(value);
    }
}
