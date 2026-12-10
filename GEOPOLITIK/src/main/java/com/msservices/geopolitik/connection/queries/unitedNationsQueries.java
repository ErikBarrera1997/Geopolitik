package com.msservices.geopolitik.connection.queries;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class unitedNationsQueries {

    public record TradeAgreement(int agreementId, int firstCountryId, String firstCountryName,
                                 int secondCountryId, String secondCountryName,
                                 String resourceName, Double agreement) {
    }

    public record Sanction(int sanctionId, int countryId, String countryName, String punisherName, String reason) {
    }

    public record ConflictParticipant(int countryId, String countryName, int casualties, int faction) {
    }

    public record Conflict(int conflictId, String conflictName, String status, int gotInto,
                           List<ConflictParticipant> participants) {
    }

    private final Connection connection;

    public unitedNationsQueries(Connection connection) {
        this.connection = connection;
    }

    public List<TradeAgreement> getActiveTradeAgreements() {
        List<TradeAgreement> agreements = new ArrayList<>();
        String sql = """
                SELECT ca.id_agreement, ca.first_member, c1.name AS firstName,
                       ca.second_member, c2.name AS secondName,
                       r.name AS resourceName, ca.agreement
                FROM ComercialAgreement ca
                JOIN Countries c1 ON c1.id_country = ca.first_member
                JOIN Countries c2 ON c2.id_country = ca.second_member
                LEFT JOIN Resources r ON r.id_resource = ca.resource_agree
                ORDER BY ca.id_agreement
                """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                double rawAgreement = rs.getDouble("agreement");
                Double agreement = rs.wasNull() ? null : rawAgreement;
                agreements.add(new TradeAgreement(
                        rs.getInt("id_agreement"),
                        rs.getInt("first_member"),
                        rs.getString("firstName"),
                        rs.getInt("second_member"),
                        rs.getString("secondName"),
                        rs.getString("resourceName"),
                        agreement
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return agreements;
    }

    public List<Sanction> getActiveSanctions() {
        List<Sanction> sanctions = new ArrayList<>();
        String sql = """
                SELECT s.id_sanctions, s.id_country, c.name AS countryName,
                       p.name AS punisherName, s.reason
                FROM Sactions s
                JOIN Countries c ON c.id_country = s.id_country
                LEFT JOIN Powers p ON p.id_power = s.id_countryPunisher
                ORDER BY s.id_sanctions
                """;

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                sanctions.add(new Sanction(
                        rs.getInt("id_sanctions"),
                        rs.getInt("id_country"),
                        rs.getString("countryName"),
                        rs.getString("punisherName"),
                        rs.getString("reason")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sanctions;
    }

    public List<Conflict> getActiveConflicts() {
        List<Conflict> conflicts = new ArrayList<>();
        String sql = """
                SELECT c.id_conflict, c.conflict_name, c.status, c.gotInto,
                       cp.id_country, co.name AS countryName, cp.casualties, cp.faction
                FROM Conflicts c
                LEFT JOIN ConflictParticipants cp ON cp.id_conflict = c.id_conflict
                LEFT JOIN Countries co ON co.id_country = cp.id_country
                WHERE c.status = 'CURRENT'
                ORDER BY c.id_conflict, cp.faction, cp.id_country
                """;

        Integer currentId = null;
        String currentName = null;
        String currentStatus = null;
        int currentGotInto = 0;
        List<ConflictParticipant> participants = new ArrayList<>();

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int conflictId = rs.getInt("id_conflict");
                if (currentId == null || conflictId != currentId) {
                    if (currentId != null) {
                        conflicts.add(new Conflict(currentId, currentName, currentStatus, currentGotInto, participants));
                    }
                    currentId = conflictId;
                    currentName = rs.getString("conflict_name");
                    currentStatus = rs.getString("status");
                    currentGotInto = rs.getInt("gotInto");
                    participants = new ArrayList<>();
                }
                int countryId = rs.getInt("id_country");
                if (!rs.wasNull()) {
                    participants.add(new ConflictParticipant(
                            countryId,
                            rs.getString("countryName"),
                            rs.getInt("casualties"),
                            rs.getInt("faction")
                    ));
                }
            }
            if (currentId != null) {
                conflicts.add(new Conflict(currentId, currentName, currentStatus, currentGotInto, participants));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return conflicts;
    }
}
