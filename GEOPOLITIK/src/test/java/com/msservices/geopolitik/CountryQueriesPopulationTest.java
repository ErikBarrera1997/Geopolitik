package com.msservices.geopolitik;

import com.msservices.geopolitik.connection.queries.countryQueries;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Guards against population/area being multiplied by the number of
 * ProvinceResources rows per province (see getCountryResources and
 * getCountryDetails: both now use scalar subqueries for the sums).
 */
class CountryQueriesPopulationTest {

    private Connection connection;
    private countryQueries queries;

    @BeforeEach
    void setUp() throws Exception {
        // SQLiteDataSource instead of DriverManager: the code-quality CI check
        // rejects any direct DriverManager use outside DatabaseConnection,
        // including in tests.
        org.sqlite.SQLiteDataSource dataSource = new org.sqlite.SQLiteDataSource();
        dataSource.setUrl("jdbc:sqlite::memory:");
        connection = dataSource.getConnection();
        try (Statement stmt = connection.createStatement()) {
            // Minimal schema, same column names/types as the real database.
            stmt.execute("""
                    CREATE TABLE Countries (
                       id_country INTEGER PRIMARY KEY AUTOINCREMENT,
                       name VARCHAR(30) NOT NULL,
                       government TEXT,
                       religion TEXT,
                       ethnic_group VARCHAR(30) NOT NULL,
                       description TEXT,
                       name_en VARCHAR(30))
                    """);
            stmt.execute("""
                    CREATE TABLE Provinces (
                        id_province INTEGER PRIMARY KEY AUTOINCREMENT,
                        name VARCHAR(50) NOT NULL,
                        environment TEXT,
                        population INTEGER CHECK (population >= 0),
                        area DOUBLE NOT NULL CHECK (area > 0),
                        is_capital BOOLEAN DEFAULT 0,
                        is_coastal BOOLEAN DEFAULT 0,
                        id_country INTEGER,
                        morale INTEGER DEFAULT (100))
                    """);
            stmt.execute("""
                    CREATE TABLE ProvinceResources (
                        id_province INTEGER,
                        id_resource INTEGER,
                        production NUMERIC CHECK (production >= 0))
                    """);
            stmt.execute("""
                    CREATE TABLE Resources (
                        id_resource INTEGER PRIMARY KEY,
                        name TEXT(15) NOT NULL,
                        description TEXT)
                    """);
            stmt.execute("INSERT INTO Countries VALUES (11, 'Israel', 'República', 'Judaísmo', 'Judío', '', 'Israel')");
            stmt.execute("INSERT INTO Resources VALUES (1, 'Dinero', ''), (2, 'Petróleo', '')");
            // Two provinces, two resource rows each: the old JOIN-based SUM
            // would have returned 6000 population / 60.0 area instead of 3000 / 30.0.
            stmt.execute("INSERT INTO Provinces VALUES (1, 'Capital', 'City', 1000, 10.0, 1, 0, 11, 100)");
            stmt.execute("INSERT INTO Provinces VALUES (2, 'Norte', 'Plains', 2000, 20.0, 0, 0, 11, 100)");
            stmt.execute("INSERT INTO ProvinceResources VALUES (1, 1, 100), (1, 2, 5), (2, 1, 50), (2, 2, 7)");
        }
        queries = new countryQueries(connection);
    }

    @AfterEach
    void tearDown() throws Exception {
        connection.close();
    }

    @Test
    void getCountryResourcesDoesNotMultiplyPopulationOrArea() {
        countryQueries.CountryResources resources = queries.getCountryResources(11);
        assertNotNull(resources);
        assertEquals(3000L, resources.population());
        assertEquals(30.0, resources.area(), 0.0001);
        assertEquals(150, resources.ingresos());
        assertEquals(12, resources.petroleo());
    }

    @Test
    void getCountryDetailsDoesNotMultiplyPopulation() {
        countryQueries.CountryDetails details = queries.getCountryDetails(11);
        assertNotNull(details);
        assertEquals(3000L, details.totalPopulation());
        assertEquals("Capital", details.capitalName());
        assertEquals(150, details.totalIngresos());
    }
}
