package com.msservices.geopolitik.controllers.country;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.countryQueries;
import com.msservices.geopolitik.connection.queries.provinceQueries;
import com.msservices.geopolitik.connection.queries.provinceQueries.Province;
import com.msservices.geopolitik.connection.queries.provinceQueries.ProvinceData;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class ProvincesOverviewController implements interaction {

    private static final int PLAYER_COUNTRY_ID = 11;

    @FXML private ImageView iconSuperior;
    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;
    @FXML private Label lblPoblacionTotal;
    @FXML private Label lblMoralMedia;
    @FXML private VBox listaProvincias;
    @FXML private Button botonAtras;

    private int countryId = PLAYER_COUNTRY_ID;
    private String countryName = "";

    @FXML
    public void initialize() {
        if (iconSuperior != null) {
            iconSuperior.setImage(loadImages.getIcon("provinces"));
        }
        botonAtras.setOnAction(e -> goBack());
        cargarProvincias();
    }

    public void setCountryData(int countryId, String countryName) {
        this.countryId = countryId;
        this.countryName = countryName == null ? "" : countryName;
        cargarProvincias();
    }

    private void cargarProvincias() {
        countryQueries queries = new countryQueries(DatabaseConnection.getInstance().getConnection());
        List<Province> provinces = queries.getProvincesByCountry(countryId);

        if (countryName.isEmpty()) {
            var country = queries.getCountryById(countryId);
            countryName = country == null ? "" : country.name();
        }

        lblTitulo.setText(countryName.isEmpty() ? "Provincias" : "Provincias de " + countryName);
        int totalProvincias = provinces.size();
        long poblacion = provinces.stream().mapToLong(Province::population).sum();
        double moral = provinces.stream().mapToInt(Province::morale).average().orElse(0);
        lblPoblacionTotal.setText(formatFunctions.formatNumber(poblacion, 0) + " habitantes");
        lblMoralMedia.setText("Moral media: " + formatFunctions.formatNumber(moral, 0) + " %");
        lblSubtitulo.setText(totalProvincias == 1 ? "1 provincia en el territorio" : totalProvincias + " provincias en el territorio");

        listaProvincias.getChildren().clear();
        if (provinces.isEmpty()) {
            listaProvincias.getChildren().add(buildEmptyLabel("No hay provincias registradas para este país."));
            return;
        }

        for (Province province : provinces) {
            listaProvincias.getChildren().add(buildRow(province));
        }
    }

    private HBox buildRow(Province province) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-accion");
        row.setCursor(Cursor.HAND);
        Tooltip.install(row, new Tooltip("Abrir la ficha de " + province.name()));

        ImageView icon = new ImageView(loadImages.getIcon(province.isCapital() ? "capital" : "provinces"));
        icon.setFitWidth(20);
        icon.setFitHeight(20);
        icon.setPreserveRatio(true);

        Label nameLabel = new Label(province.isCapital() ? province.name() + " (Capital)" : province.name());
        nameLabel.getStyleClass().add("fila-titulo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label populationLabel = new Label("Población: " + formatFunctions.formatNumber(province.population(), 0));
        populationLabel.getStyleClass().add("fila-detalle");

        Label areaLabel = new Label("Área: " + formatFunctions.formatNumber(province.area(), 1));
        areaLabel.getStyleClass().add("fila-detalle");

        Label moraleLabel = new Label("Moral: " + province.morale() + " %");
        moraleLabel.getStyleClass().add(moralClass(province.morale()));

        row.getChildren().addAll(icon, nameLabel, spacer, populationLabel, areaLabel, moraleLabel);
        row.setOnMouseClicked(e -> openProvinceView(province));
        return row;
    }

    private String moralClass(int morale) {
        if (morale >= 70) return "moral-alta";
        if (morale >= 40) return "moral-media";
        return "moral-baja";
    }

    private Label buildEmptyLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("lista-vacia");
        return label;
    }

    private void openProvinceView(Province province) {
        try {
            provinceQueries queries = new provinceQueries(DatabaseConnection.getInstance().getConnection());
            ProvinceData data = queries.getProvinceData(province.name(), countryId);
            if (data == null) return;

            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/msservices/geopolitik/views/countryViews/provinceView.fxml"));
            Parent root = loader.load();
            ProvinceViewControllers controller = loader.getController();
            controller.setProvinceData(data, countryName);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(botonAtras.getScene().getWindow());
            stage.setTitle(province.name());
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
