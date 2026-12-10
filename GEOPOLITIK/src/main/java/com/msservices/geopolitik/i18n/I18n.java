package com.msservices.geopolitik.i18n;

import javafx.fxml.FXMLLoader;

import java.net.URL;
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;

/** Idioma, textos y formatos localizados de la interfaz. */
public final class I18n {
    private static final String BUNDLE_BASE = "com.msservices.geopolitik.i18n.messages";
    private static final String LANGUAGE_PREFERENCE = "language";
    private static final Locale SPANISH = Locale.forLanguageTag("es-ES");
    private static final Locale ENGLISH = Locale.forLanguageTag("en-US");

    private static final Map<String, String> CATALOG_KEYS = Map.ofEntries(
            Map.entry("Agrícultura", "data.resource.agriculture"),
            Map.entry("Agricultura", "data.resource.agriculture.alt"),
            Map.entry("Acero", "data.resource.steel"),
            Map.entry("Carbón", "data.resource.coal"),
            Map.entry("Dinero", "data.resource.money"),
            Map.entry("Electricidad", "data.resource.electricity"),
            Map.entry("Gas natural", "data.resource.gas"),
            Map.entry("Industria", "data.resource.industry"),
            Map.entry("Madera", "data.resource.wood"),
            Map.entry("Oro", "data.resource.gold"),
            Map.entry("Pesca", "data.resource.fishing"),
            Map.entry("Petróleo", "data.resource.oil"),
            Map.entry("Tierras raras", "data.resource.rareEarth"),
            Map.entry("Uranio", "data.resource.uranium"),
            Map.entry("Civil", "data.type.civil"),
            Map.entry("Militar", "data.type.military"),
            Map.entry("Anarquía", "data.government.anarchy"),
            Map.entry("Dictadura", "data.government.dictatorship"),
            Map.entry("Monarquía absoluta", "data.government.absoluteMonarchy"),
            Map.entry("Monarquía parlamentaria", "data.government.parliamentaryMonarchy"),
            Map.entry("República", "data.government.republic"),
            Map.entry("Teocrácia", "data.government.theocracy"),
            Map.entry("tierra", "data.category.land"),
            Map.entry("aire", "data.category.air"),
            Map.entry("mar", "data.category.sea"),
            Map.entry("misil", "data.category.missile"),
            Map.entry("Vehículo de asalto", "data.weapon.assaultVehicle"),
            Map.entry("Tanque", "data.weapon.tank"),
            Map.entry("Helicóptero de ataque", "data.weapon.attackHelicopter"),
            Map.entry("Dron de ataque", "data.weapon.attackDrone"),
            Map.entry("Dron de reconocimiento", "data.weapon.reconDrone"),
            Map.entry("Caza", "data.weapon.fighter"),
            Map.entry("Bombardero", "data.weapon.bomber"),
            Map.entry("Avión de ataque", "data.weapon.attackAircraft"),
            Map.entry("Misil de crucero", "data.weapon.cruiseMissile"),
            Map.entry("Misil balístico", "data.weapon.ballisticMissile"),
            Map.entry("Destructor", "data.weapon.destroyer"),
            Map.entry("Submarino", "data.weapon.submarine"),
            Map.entry("Portaaviones", "data.weapon.aircraftCarrier"),
            Map.entry("Systema antiaéreo", "data.weapon.airDefense"),
            Map.entry("Sistema antimisiles", "data.weapon.antiMissile"),
            Map.entry("Infantería", "data.weapon.infantry"),
            Map.entry("Fuerzas especiales", "data.weapon.specialForces"),
            Map.entry("Insurgencia", "data.weapon.insurgency"),
            Map.entry("Mercenarios", "data.weapon.mercenaries"),
            Map.entry("Artillería", "data.weapon.artillery"),
            Map.entry("Artillería propulsada", "data.weapon.selfPropelledArtillery"),
            Map.entry("Aeronáutica", "data.improvement.aeronautics.name"),
            Map.entry("Armas biológicas", "data.improvement.biologicalWeapons.name"),
            Map.entry("Armas nucleares", "data.improvement.nuclearWeapons.name"),
            Map.entry("Armas químicas", "data.improvement.chemicalWeapons.name"),
            Map.entry("Bienestar social", "data.improvement.socialWelfare.name"),
            Map.entry("Biotecnología", "data.improvement.biotechnology.name"),
            Map.entry("Espionaje mejorado", "data.improvement.enhancedEspionage.name"),
            Map.entry("Extracción de uranio", "data.improvement.uraniumExtraction.name"),
            Map.entry("Fracking", "data.improvement.fracking.name"),
            Map.entry("Mejoras de aserradero", "data.improvement.sawmill.name"),
            Map.entry("Mejoras en industria siderúrgica", "data.improvement.steelmaking.name"),
            Map.entry("Minería mejorada", "data.improvement.mining.name"),
            Map.entry("Pesca de arrastre", "data.improvement.trawling.name"),
            Map.entry("Producción mejorada", "data.improvement.improvedProduction.name"),
            Map.entry("Programa de misiles", "data.improvement.missileProgram.name"),
            Map.entry("Programa espacial", "data.improvement.spaceProgram.name"),
            Map.entry("Reactores modulares pequeños", "data.improvement.smallModularReactors.name"),
            Map.entry("Tecnología de drones", "data.improvement.droneTechnology.name"),
            Map.entry("Refinería", "data.infrastructure.refinery"),
            Map.entry("Astillero", "data.infrastructure.shipyard"),
            Map.entry("central nuclear", "data.infrastructure.nuclearPlant"),
            Map.entry("Central eléctrica", "data.infrastructure.powerPlant"),
            Map.entry("Campos de cultivo", "data.infrastructure.farmland"),
            Map.entry("Barracones", "data.infrastructure.barracks"),
            Map.entry("Centro de investigación", "data.infrastructure.researchCenter"),
            Map.entry("Laboratorio", "data.infrastructure.laboratory"),
            Map.entry("Fábrica", "data.infrastructure.factory"),
            Map.entry("Mina", "data.infrastructure.mine"),
            Map.entry("Aeródromo", "data.infrastructure.airfield"),
            Map.entry("Pozo petroléro", "data.infrastructure.oilWell"),
            Map.entry("Puerto", "data.infrastructure.port"),
            Map.entry("Planta siderúrgica", "data.infrastructure.steelMill"),
            Map.entry("Silos de misiles", "data.infrastructure.missileSilos"),
            Map.entry("Plataforma de lanzamiento", "data.infrastructure.launchPlatform"),
            Map.entry("Plataforma", "data.infrastructure.platform"),
            Map.entry("Agencia de inteligencia", "data.infrastructure.intelligenceAgency"),
            Map.entry("Ensambladora de armas", "data.infrastructure.weaponsFactory"),
            Map.entry("Aserradero", "data.infrastructure.sawmill"),
            Map.entry("Sacos de arena", "data.infrastructure.sandbags"),
            Map.entry("Búnker", "data.infrastructure.bunker"),
            Map.entry("Trinchera", "data.infrastructure.trench"),
            Map.entry("Dientes de dragón", "data.infrastructure.dragonTeeth"),
            Map.entry("Poblacion civil", "data.target.civilianPopulation")
    );

    private static volatile Locale locale = initialLocale();
    private static volatile ResourceBundle messages = loadBundle(locale);

    private I18n() {
    }

    private static Locale initialLocale() {
        String saved = readSavedLanguage();
        if ("en".equalsIgnoreCase(saved)) return ENGLISH;
        if ("es".equalsIgnoreCase(saved)) return SPANISH;
        return Locale.getDefault().getLanguage().equalsIgnoreCase("en") ? ENGLISH : SPANISH;
    }

    private static String readSavedLanguage() {
        try {
            return Preferences.userNodeForPackage(I18n.class).get(LANGUAGE_PREFERENCE, "");
        } catch (RuntimeException ignored) {
            return "";
        }
    }

    private static ResourceBundle loadBundle(Locale selectedLocale) {
        return ResourceBundle.getBundle(BUNDLE_BASE, selectedLocale);
    }

    public static synchronized void setLanguage(String languageCode) {
        Locale selected = switch (languageCode == null ? "" : languageCode.toLowerCase(Locale.ROOT)) {
            case "es", "es-es" -> SPANISH;
            case "en", "en-us", "en-gb" -> ENGLISH;
            default -> throw new IllegalArgumentException("Idioma no soportado: " + languageCode);
        };
        locale = selected;
        messages = loadBundle(selected);
        try {
            Preferences.userNodeForPackage(I18n.class).put(LANGUAGE_PREFERENCE, selected.getLanguage());
        } catch (RuntimeException ignored) {
            // La localización funciona aunque el entorno no permita guardar preferencias.
        }
    }

    public static Locale locale() {
        return locale;
    }

    public static FXMLLoader loader(URL location) {
        FXMLLoader loader = new FXMLLoader(location);
        loader.setResources(messages);
        return loader;
    }

    public static String text(String key) {
        return messages.getString(key);
    }

    public static String textOrDefault(String key, String fallback) {
        return messages.containsKey(key) ? messages.getString(key) : fallback;
    }

    public static boolean matches(String key, String value) {
        return value != null && text(key).equals(value);
    }

    public static String format(String key, Object... arguments) {
        return new MessageFormat(text(key), locale).format(arguments);
    }

    public static String formatNumber(Number value, int maximumFractionDigits) {
        NumberFormat format = NumberFormat.getNumberInstance(locale);
        format.setMaximumFractionDigits(maximumFractionDigits);
        format.setMinimumFractionDigits(0);
        return format.format(value);
    }

    /** Localiza valores catalogados; conserva nombres propios y contenido sin traducción. */
    public static String catalog(String sourceValue) {
        if (sourceValue == null) return null;
        String key = CATALOG_KEYS.get(sourceValue);
        return key == null ? sourceValue : text(key);
    }

    public static String catalogDescription(String sourceName, String sourceDescription) {
        String key = switch (sourceName == null ? "" : sourceName) {
            case "Aeronáutica" -> "data.improvement.aeronautics.description";
            case "Armas biológicas" -> "data.improvement.biologicalWeapons.description";
            case "Armas nucleares" -> "data.improvement.nuclearWeapons.description";
            case "Armas químicas" -> "data.improvement.chemicalWeapons.description";
            case "Bienestar social" -> "data.improvement.socialWelfare.description";
            case "Biotecnología" -> "data.improvement.biotechnology.description";
            case "Espionaje mejorado" -> "data.improvement.enhancedEspionage.description";
            case "Extracción de uranio" -> "data.improvement.uraniumExtraction.description";
            case "Fracking" -> "data.improvement.fracking.description";
            case "Mejoras de aserradero" -> "data.improvement.sawmill.description";
            case "Mejoras en industria siderúrgica" -> "data.improvement.steelmaking.description";
            case "Minería mejorada" -> "data.improvement.mining.description";
            case "Pesca de arrastre" -> "data.improvement.trawling.description";
            case "Producción mejorada" -> "data.improvement.improvedProduction.description";
            case "Programa de misiles" -> "data.improvement.missileProgram.description";
            case "Programa espacial" -> "data.improvement.spaceProgram.description";
            case "Reactores modulares pequeños" -> "data.improvement.smallModularReactors.description";
            case "Tecnología de drones" -> "data.improvement.droneTechnology.description";
            default -> null;
        };
        return key == null ? sourceDescription : text(key);
    }
}
