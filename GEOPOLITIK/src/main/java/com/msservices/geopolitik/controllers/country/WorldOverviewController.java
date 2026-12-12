package com.msservices.geopolitik.controllers.country;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.countryQueries;
import com.msservices.geopolitik.connection.queries.countryQueries.Country;
import com.msservices.geopolitik.functions.countryVisuals;
import com.msservices.geopolitik.init.loadFlags;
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
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class WorldOverviewController implements interaction {

    @FXML private ImageView iconSuperior;
    @FXML private Label lblResumen;
    @FXML private TextField campoBusqueda;
    @FXML private VBox listaPaises;
    @FXML private Button botonAtras;

    private List<Country> countries = List.of();

    @FXML
    public void initialize() {
        if (iconSuperior != null) {
            iconSuperior.setImage(loadImages.getIcon("world"));
        }
        botonAtras.setOnAction(e -> goBack());

        countryQueries queries = new countryQueries(DatabaseConnection.getInstance().getConnection());
        countries = queries.getCountries();
        lblResumen.setText(countries.size() + " países registrados · Selecciona uno para abrir su ficha");

        campoBusqueda.textProperty().addListener((obs, oldValue, newValue) -> renderPaises(newValue));
        renderPaises("");
    }

    private void renderPaises(String filter) {
        String query = filter == null ? "" : filter.trim().toLowerCase();
        listaPaises.getChildren().clear();

        List<Country> filtered = countries.stream()
                .filter(country -> query.isEmpty()
                        || country.name().toLowerCase().contains(query)
                        || (country.government() != null && country.government().toLowerCase().contains(query)))
                .toList();

        if (filtered.isEmpty()) {
            listaPaises.getChildren().add(buildEmptyLabel("No hay países que coincidan con la búsqueda."));
            return;
        }

        for (Country country : filtered) {
            listaPaises.getChildren().add(buildRow(country));
        }
    }

    private HBox buildRow(Country country) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-accion");
        row.setCursor(Cursor.HAND);
        Tooltip.install(row, new Tooltip(country.description() == null
                ? "Abrir la ficha de " + country.name()
                : country.description()));

        ImageView flagView = new ImageView();
        flagView.setFitWidth(28);
        flagView.setFitHeight(18);
        flagView.setPreserveRatio(true);
        var flag = loadFlags.getFlags(country.idCountry());
        if (flag != null) {
            flagView.setImage(new Image(flag.path(), 28, 18, true, true));
        }

        Label nameLabel = new Label(country.name());
        nameLabel.getStyleClass().add("fila-titulo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ImageView governmentIcon = new ImageView(
                loadImages.getIcon(countryVisuals.governmentIconKey(country.government())));
        governmentIcon.setFitWidth(16);
        governmentIcon.setFitHeight(16);
        governmentIcon.setPreserveRatio(true);

        Label governmentLabel = new Label(country.government());
        governmentLabel.getStyleClass().add("fila-detalle");

        row.getChildren().addAll(flagView, nameLabel, spacer, governmentIcon, governmentLabel);
        row.setOnMouseClicked(e -> openCountryView(country));
        return row;
    }

    private Label buildEmptyLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("lista-vacia");
        return label;
    }

    private void openCountryView(Country country) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/msservices/geopolitik/views/countryViews/countryView.fxml"));
            Parent root = loader.load();
            CountryViewControllers controller = loader.getController();
            controller.setCountryData(country.name(), country.idCountry());

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(botonAtras.getScene().getWindow());
            stage.setTitle(country.name());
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
