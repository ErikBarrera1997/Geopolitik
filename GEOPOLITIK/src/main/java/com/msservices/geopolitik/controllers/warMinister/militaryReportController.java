package com.msservices.geopolitik.controllers.warMinister;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.militaryQueries;
import com.msservices.geopolitik.connection.queries.militaryQueries.ProvinceForce;
import com.msservices.geopolitik.connection.queries.militaryQueries.ProvinceInfrastructure;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class militaryReportController implements interaction {

    private static final int PLAYER_COUNTRY_ID = 11;

    @FXML private Label reportIcon;
    @FXML private VBox reportsList;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        backButton.setOnAction(e -> goBack());
        applyEmblem();
        cargarReportes();
    }

    private void applyEmblem() {
        Image image = loadImages.getIcon("agency");
        if (image == null) {
            return;
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(32);
        view.setFitHeight(32);
        view.setPreserveRatio(true);
        reportIcon.setGraphic(view);
    }

    private void cargarReportes() {
        militaryQueries queries = new militaryQueries(DatabaseConnection.getInstance().getConnection());
        List<ProvinceForce> forces = queries.getForcesByCountry(PLAYER_COUNTRY_ID);
        List<ProvinceInfrastructure> infrastructure =
                queries.getMilitaryInfrastructureByCountry(PLAYER_COUNTRY_ID);

        Map<String, List<ProvinceForce>> fuerzasPorProvincia = new LinkedHashMap<>();
        for (ProvinceForce force : forces) {
            fuerzasPorProvincia.computeIfAbsent(force.provinceName(), k -> new ArrayList<>()).add(force);
        }

        Map<String, List<ProvinceInfrastructure>> infraPorProvincia = new LinkedHashMap<>();
        for (ProvinceInfrastructure infra : infrastructure) {
            infraPorProvincia.computeIfAbsent(infra.provinceName(), k -> new ArrayList<>()).add(infra);
        }

        java.util.Set<String> provincias = new java.util.LinkedHashSet<>();
        provincias.addAll(fuerzasPorProvincia.keySet());
        provincias.addAll(infraPorProvincia.keySet());

        reportsList.getChildren().clear();

        int totalUnidades = forces.stream().mapToInt(ProvinceForce::quantity).sum();
        reportsList.getChildren().add(buildSummaryRow(totalUnidades, provincias.size(), infrastructure.size()));

        if (provincias.isEmpty()) {
            Label vacio = new Label("No hay fuerzas ni infraestructura militar registradas para este país.");
            vacio.setWrapText(true);
            vacio.getStyleClass().add("lista-vacia");
            reportsList.getChildren().add(vacio);
            return;
        }

        for (String provincia : provincias) {
            reportsList.getChildren().add(buildProvinceReport(
                    provincia,
                    fuerzasPorProvincia.getOrDefault(provincia, List.of()),
                    infraPorProvincia.getOrDefault(provincia, List.of())));
        }
    }

    private HBox buildSummaryRow(int totalUnidades, int totalProvincias, int totalInfra) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-cuartel");

        Label titulo = new Label("Resumen de fuerza");
        titulo.getStyleClass().add("fila-titulo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label detalle = new Label(formatFunctions.formatNumber(totalUnidades, 0) + " unidades · "
                + totalProvincias + " provincias · "
                + totalInfra + " instalaciones militares");
        detalle.getStyleClass().add("texto-dato");

        row.getChildren().addAll(titulo, spacer, detalle);
        return row;
    }

    private VBox buildProvinceReport(String provincia, List<ProvinceForce> fuerzas,
                                     List<ProvinceInfrastructure> infra) {
        VBox card = new VBox(4);
        card.getStyleClass().add("tarjeta-reporte");

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);

        Label nombre = new Label(provincia);
        nombre.getStyleClass().add("fila-titulo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        int total = fuerzas.stream().mapToInt(ProvinceForce::quantity).sum();
        Label totalLabel = new Label(formatFunctions.formatNumber(total, 0) + " unidades");
        totalLabel.getStyleClass().add("texto-dato");

        header.getChildren().addAll(nombre, spacer, totalLabel);
        card.getChildren().add(header);

        if (fuerzas.isEmpty()) {
            Label sinFuerzas = new Label("Sin unidades desplegadas.");
            sinFuerzas.getStyleClass().add("texto-dato");
            card.getChildren().add(sinFuerzas);
        } else {
            for (ProvinceForce fuerza : fuerzas) {
                card.getChildren().add(buildDetailRow(
                        "Fuerzas", fuerza.weaponName() + " · " + formatFunctions.formatNumber(fuerza.quantity(), 0)));
            }
        }

        for (ProvinceInfrastructure instalacion : infra) {
            card.getChildren().add(buildDetailRow(
                    "Instalación",
                    instalacion.infraName()
                            + " · x" + instalacion.quantity()
                            + (instalacion.level() > 0 ? " (nivel " + instalacion.level() + ")" : "")));
        }

        if (fuerzas.isEmpty() && infra.isEmpty()) {
            Label sinDatos = new Label("Sin datos militares para esta provincia.");
            sinDatos.getStyleClass().add("texto-dato");
            card.getChildren().add(sinDatos);
        }

        return card;
    }

    private HBox buildDetailRow(String categoria, String detalle) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label categoriaLabel = new Label(categoria + ":");
        categoriaLabel.getStyleClass().add("texto-dato");
        categoriaLabel.setMinWidth(80);

        Label detalleLabel = new Label(detalle);
        detalleLabel.getStyleClass().add("fila-detalle");
        detalleLabel.setWrapText(true);

        row.getChildren().addAll(categoriaLabel, detalleLabel);
        return row;
    }

    @Override
    public void goBack() {
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.close();
    }

    @Override
    public void goAhead() {
    }
}
