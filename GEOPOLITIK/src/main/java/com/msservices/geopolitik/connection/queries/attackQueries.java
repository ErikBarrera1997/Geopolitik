package com.msservices.geopolitik.connection.queries;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class attackQueries {

    public record ProvinceObjective(int idProvince, String provinceName, int idObjective, String objectiveName, int objectiveQuantity) {
    }

    public record ProvinceWeapon(int idProvince, String provinceName, int idWeapon, String weaponName, int quantity) {
    }


    private final Connection connection;

    public attackQueries(Connection connection) {
        this.connection = connection;
    }

    public List<ProvinceObjective> getCivilInfrastructureByCountry(int idCountry) {
        return getInfrastructureByType(idCountry, "Civil");
    }

    public List<ProvinceObjective> getMilitaryInfrastructureByCountry(int idCountry) {
        return getInfrastructureByType(idCountry, "Militar");
    }

    private List<ProvinceObjective> getInfrastructureByType(int idCountry, String type) {
        List<ProvinceObjective> result = new ArrayList<>();
        String sql = """
            SELECT
                p.id_province,
                p.name AS province_name,
                pi.id_infraestructure,
                i.name AS infra_name,
                pi.quantity
            FROM Provinces p
            LEFT JOIN ProvinceInfraestructure pi
                   ON pi.id_province = p.id_province
                  AND pi.id_infraestructure IN (SELECT id_infraestructure FROM Infraestructure WHERE type = ?)
            LEFT JOIN Infraestructure i ON i.id_infraestructure = pi.id_infraestructure
            WHERE p.id_country = ?
            ORDER BY p.id_province, i.name
            """;
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, type);
            stmt.setInt(2, idCountry);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(new ProvinceObjective(
                        rs.getInt("id_province"),
                        rs.getString("province_name"),
                        rs.getInt("id_infraestructure"),
                        rs.getString("infra_name"),
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<ProvinceObjective> getCiviliansByCountry(int idCountry) {
        List<ProvinceObjective> result = new ArrayList<>();
        String sql = """
            SELECT
                p.id_province,
                p.name AS province_name,
                p.population
            FROM Provinces p
            WHERE p.id_country = ?
            ORDER BY p.id_province
            """;
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCountry);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                int idProvince = rs.getInt("id_province");
                result.add(new ProvinceObjective(
                        idProvince,
                        rs.getString("province_name"),
                        idProvince,
                        "Población civil",
                        rs.getInt("population")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<ProvinceObjective> getMilitaryObjectivesByCountry(int idCountry) {
        List<ProvinceObjective> result = new ArrayList<>();
        String sql = """
            SELECT
                p.id_province,
                p.name AS province_name,
                w.id_weapon,
                w.name AS weapon_name,
                pd.quantity
            FROM ProvinceDefenses pd
            JOIN Provinces p ON pd.id_province = p.id_province
            JOIN Weapons w ON pd.id_weapon = w.id_weapon
            WHERE p.id_country = ?
            ORDER BY p.id_province, w.name
            """;
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCountry);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(new ProvinceObjective(
                        rs.getInt("id_province"),
                        rs.getString("province_name"),
                        rs.getInt("id_weapon"),
                        rs.getString("weapon_name"),
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<ProvinceWeapon> getProvincesByWeapon(int idCountry, int idWeapon) {
        List<ProvinceWeapon> result = new ArrayList<>();
        String sql = """
            SELECT
                p.id_province,
                p.name AS province_name,
                w.id_weapon,
                w.name AS weapon_name,
                COALESCE(pd.quantity, 0) AS quantity
            FROM Provinces p
            LEFT JOIN ProvinceDefenses pd
                   ON pd.id_province = p.id_province
                  AND pd.id_weapon = ?
            LEFT JOIN Weapons w ON w.id_weapon = ?
            WHERE p.id_country = ?
            ORDER BY p.id_province
            """;
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idWeapon);
            stmt.setInt(2, idWeapon);
            stmt.setInt(3, idCountry);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(new ProvinceWeapon(
                        rs.getInt("id_province"),
                        rs.getString("province_name"),
                        rs.getInt("id_weapon"),
                        rs.getString("weapon_name"),
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    /** Total amount of a weapon across all provinces of a country. */
    public int getTotalWeaponByCountry(int idCountry, int idWeapon) {
        String sql = """
            SELECT COALESCE(SUM(pd.quantity), 0) AS total
            FROM ProvinceDefenses pd
            JOIN Provinces p ON p.id_province = pd.id_province
            WHERE p.id_country = ? AND pd.id_weapon = ?
            """;
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCountry);
            stmt.setInt(2, idWeapon);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<ProvinceWeapon> getWeaponsByProvince(String provinceName, int idCountry) {
        List<ProvinceWeapon> result = new ArrayList<>();
        String sql = """
            SELECT
                p.id_province,
                p.name AS province_name,
                w.id_weapon,
                w.name AS weapon_name,
                pd.quantity
            FROM Provinces p
            JOIN ProvinceDefenses pd ON pd.id_province = p.id_province AND pd.quantity > 0
            JOIN Weapons w ON w.id_weapon = pd.id_weapon
            WHERE p.name = ? AND p.id_country = ?
            ORDER BY w.name
            """;
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, provinceName);
            stmt.setInt(2, idCountry);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(new ProvinceWeapon(
                        rs.getInt("id_province"),
                        rs.getString("province_name"),
                        rs.getInt("id_weapon"),
                        rs.getString("weapon_name"),
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public int getProvinceIdByName(String provinceName, int idCountry) {
        String sql = "SELECT id_province FROM Provinces WHERE name = ? AND id_country = ?";
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, provinceName);
            stmt.setInt(2, idCountry);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id_province");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<String> getProvinceNamesByCountry(int idCountry) {
        List<String> result = new ArrayList<>();
        String sql = "SELECT name FROM Provinces WHERE id_country = ?";
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idCountry);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public String getWeaponName(int idWeapon) {
        String sql = "SELECT name FROM Weapons WHERE id_weapon = ?";
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idWeapon);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Weapon type in the Weapons table (tierra, aire, misil, mar). */
    public String getWeaponType(int idWeapon) {
        String sql = "SELECT type FROM Weapons WHERE id_weapon = ?";
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idWeapon);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("type");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<ProvinceObjective> getCivilInfrastructureByProvince(String provinceName, int idCountry) {
        return getInfrastructureByProvinceAndType(provinceName, idCountry, "Civil");
    }

    public List<ProvinceObjective> getMilitaryInfrastructureByProvince(String provinceName, int idCountry) {
        return getInfrastructureByProvinceAndType(provinceName, idCountry, "Militar");
    }

    private List<ProvinceObjective> getInfrastructureByProvinceAndType(String provinceName, int idCountry, String type) {
        List<ProvinceObjective> result = new ArrayList<>();
        String sql = """
            SELECT
                p.id_province,
                p.name AS province_name,
                pi.id_infraestructure,
                i.name AS infra_name,
                pi.quantity
            FROM Provinces p
            LEFT JOIN ProvinceInfraestructure pi
                   ON pi.id_province = p.id_province
                  AND pi.id_infraestructure IN (SELECT id_infraestructure FROM Infraestructure WHERE type = ?)
            LEFT JOIN Infraestructure i ON i.id_infraestructure = pi.id_infraestructure
            WHERE p.name = ? AND p.id_country = ?
            ORDER BY i.name
            """;
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, type);
            stmt.setString(2, provinceName);
            stmt.setInt(3, idCountry);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                int idInfra = rs.getInt("id_infraestructure");
                String infraName = rs.getString("infra_name");
                result.add(new ProvinceObjective(
                        rs.getInt("id_province"),
                        rs.getString("province_name"),
                        idInfra,
                        infraName,
                        rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public List<ProvinceObjective> getCiviliansByProvince(String provinceName, int idCountry) {
        List<ProvinceObjective> result = new ArrayList<>();
        String sql = """
            SELECT
                p.id_province,
                p.name AS province_name,
                p.population
            FROM Provinces p
            WHERE p.name = ? AND p.id_country = ?
            """;
        try (var stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, provinceName);
            stmt.setInt(2, idCountry);
            var rs = stmt.executeQuery();
            while (rs.next()) {
                int idProvince = rs.getInt("id_province");
                result.add(new ProvinceObjective(
                        idProvince,
                        rs.getString("province_name"),
                        idProvince,
                        "Población civil",
                        rs.getInt("population")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }
}
