package com.msservices.geopolitik.connection.queries;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class militaryQueries {

    public record ProvinceForce(String provinceName, String weaponName, int quantity) {
    }

    public record ProvinceInfrastructure(String provinceName, String infraName, int quantity, int level) {
    }

    private final Connection connection;

    public militaryQueries(Connection connection) {
        this.connection = connection;
    }

    public List<ProvinceForce> getForcesByCountry(int idCountry) {
        List<ProvinceForce> result = new ArrayList<>();
        String sql = """
            SELECT p.name AS province_name, w.name AS weapon_name, SUM(pd.quantity) AS quantity
            FROM ProvinceDefenses pd
            JOIN Provinces p ON p.id_province = pd.id_province
            JOIN Weapons w ON w.id_weapon = pd.id_weapon
            WHERE p.id_country = ?
            GROUP BY p.id_province, w.name
            ORDER BY p.id_province, w.name
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCountry);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new ProvinceForce(
                            rs.getString("province_name"),
                            rs.getString("weapon_name"),
                            rs.getInt("quantity")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<ProvinceInfrastructure> getMilitaryInfrastructureByCountry(int idCountry) {
        List<ProvinceInfrastructure> result = new ArrayList<>();
        String sql = """
            SELECT p.name AS province_name, i.name AS infra_name, pi.quantity, pi.level
            FROM ProvinceInfraestructure pi
            JOIN Provinces p ON p.id_province = pi.id_province
            JOIN Infraestructure i ON i.id_infraestructure = pi.id_infraestructure
            WHERE p.id_country = ? AND i.type = 'Militar'
            ORDER BY p.id_province, i.name
            """;

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCountry);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new ProvinceInfrastructure(
                            rs.getString("province_name"),
                            rs.getString("infra_name"),
                            rs.getInt("quantity"),
                            rs.getInt("level")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}
