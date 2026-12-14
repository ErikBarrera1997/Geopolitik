package com.msservices.geopolitik.controllers.country;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.countryQueries;
import com.msservices.geopolitik.connection.queries.provinceQueries.Province;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProvinceDetailController implements interaction {

    private static final int PLAYER_COUNTRY_ID = 11;

    @FXML private Pane mapaPanel;
    @FXML private Label lblPoblacion;
    @FXML private Label lblArea;
    @FXML private Label lblBioma;
    @FXML private ListView<String> listaRecursos;
    @FXML private CheckBox chkPoblacion;
    @FXML private CheckBox chkArea;
    @FXML private CheckBox chkBioma;
    @FXML private javafx.scene.control.Button botonAtras;

    private Province selectedProvince;

    @FXML
    public void initialize() {
        botonAtras.setOnAction(e -> goBack());

        // Cargar provincias del país id = 11 y mostrar la primera
        countryQueries queries = new countryQueries(DatabaseConnection.getInstance().getConnection());
        List<Province> provincias = queries.getProvincesByCountry(PLAYER_COUNTRY_ID);
        if (provincias.isEmpty()) {
            lblPoblacion.setText("Sin datos");
            lblArea.setText("Sin datos");
            lblBioma.setText("Sin datos");
            return;
        }
        selectedProvince = provincias.get(0);
        renderProvince(selectedProvince);
    }

    private void renderProvince(Province p) {
        lblPoblacion.setText(formatFunctions.formatNumber(p.population(), 0));
        lblArea.setText(formatFunctions.formatNumber(p.area(), 1) + " km²");
        lblBioma.setText(p.environment() == null ? "Desconocido" : p.environment());

        chkPoblacion.setSelected(false);
        chkArea.setSelected(false);
        chkBioma.setSelected(false);

        cargarRecursos(p.idProvince());
    }

    private void cargarRecursos(int idProvince) {
        listaRecursos.getItems().clear();

        String sql = """
            SELECT r.name, pr.production
            FROM ProvinceResources pr
            JOIN Resources r ON r.id_resource = pr.id_resource
            WHERE pr.id_province = ?
            ORDER BY r.name
            """;

        List<String> recursos = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idProvince);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String nombre = rs.getString("name");
                    int cantidad = rs.getInt("production");
                    recursos.add(nombre + ": " + cantidad);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (recursos.isEmpty()) {
            recursos.add("Sin recursos registrados");
        }

        listaRecursos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                if (empty || item == null) {
                    getStyleClass().remove("fila-accion");
                } else {
                    getStyleClass().add("fila-accion");
                }
            }
        });

        listaRecursos.getItems().addAll(recursos);
    }

    @Override
    public void goBack() {
        Stage stage = (Stage) botonAtras.getScene().getWindow();
        stage.close();
    }

    @Override
    public void goAhead() {
    }
}
