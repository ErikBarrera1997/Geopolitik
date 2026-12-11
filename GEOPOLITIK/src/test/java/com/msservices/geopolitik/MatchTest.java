package com.msservices.geopolitik;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchTest {

    @Test
    void gsonPopulatesCountryFromMatchJson() {
        String json = """
                {"map": "img/maps/middleeast1.png",
                 "rules": ["accelerated"],
                 "country": "Israel",
                 "flag": "Israel.png",
                 "leader": "Netanyahu.png",
                 "database": "middleeast.db"}""";
        Match match = new Gson().fromJson(json, Match.class);
        assertEquals("Israel", match.getCountry());
        assertEquals("img/maps/middleeast1.png", match.getMap());
    }

    @Test
    void realMatchJsonHasCountryIsrael() throws Exception {
        // Surefire runs from GEOPOLITIK/, so the file lives one level up.
        Path matchJson = Path.of("..", "matchs", "match.json");
        if (!Files.exists(matchJson)) {
            matchJson = Path.of("matchs", "match.json");
        }
        assertTrue(Files.exists(matchJson), "matchs/match.json not found");
        Match match = new Gson().fromJson(Files.readString(matchJson), Match.class);
        assertEquals("Israel", match.getCountry());
    }
}
