package com.msservices.geopolitik;

import com.msservices.geopolitik.i18n.I18n;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** No JavaFX toolkit needed: I18n only loads resource bundles. */
class I18nTest {

    @Test
    void catalogTranslatesKnownValuesAndKeepsUnknownOnes() {
        I18n.setLanguage("es");
        assertEquals("Petróleo", I18n.catalog("Petróleo"));
        I18n.setLanguage("en");
        assertEquals("Oil", I18n.catalog("Petróleo"));
        assertEquals("Israel", I18n.catalog("Israel"));
    }

    @Test
    void textAndNumberFormattingFollowTheSelectedLanguage() {
        I18n.setLanguage("es");
        assertEquals("Geopolitik", I18n.text("app.title"));
        assertEquals("1.234", I18n.formatNumber(1234, 0));
        I18n.setLanguage("en");
        assertEquals("Geopolitik", I18n.text("app.title"));
        assertEquals("1,234", I18n.formatNumber(1234, 0));
    }
}
