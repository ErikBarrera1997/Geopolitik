package com.msservices.geopolitik.connection.queries;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class eventQueries {

    public record GameEvent(int idEvent, String date, String type, String description) {
    }

    private final Connection connection;

    public eventQueries(Connection connection) {
        this.connection = connection;
    }

    public List<GameEvent> getEvents() {
        List<GameEvent> events = new ArrayList<>();
        // "descirption" is the historical column name in the shipped database.
        String sql = "SELECT id_event, date, type, descirption FROM LastEvents ORDER BY date DESC, id_event DESC";

        try (var stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                events.add(new GameEvent(
                        rs.getInt("id_event"),
                        rs.getString("date"),
                        rs.getString("type"),
                        rs.getString("descirption")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }
}
