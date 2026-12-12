package com.msservices.geopolitik.controllers.unitedNations;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries;
import com.msservices.geopolitik.functions.infoDialog;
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
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class unitedNationsMainController implements interaction {

    @FXML
    private MenuBar topMenuBar;

    @FXML
    private MenuItem miComercio;

    @FXML
    private MenuItem miSanciones;

    @FXML
    private MenuItem miConflictos;

    @FXML
    private MenuItem miAsamblea;

    @FXML
    private Label unIcon;

    @FXML
    private Label titleLabel;

    @FXML
    private HBox resolutionCarousel;

    @FXML
    private Label carouselItem1;

    @FXML
    private Label carouselItem2;

    @FXML
    private Label carouselItem3;

    @FXML
    private Label carouselItem4;

    @FXML
    private Label carouselItem5;

    @FXML
    private VBox resolutionList;

    @FXML
    private Button backButton;

    @FXML
    public void initialize() {
        applyGraphic(unIcon, "world", 30);
        applyGraphic(carouselItem1, "world", 20);
        applyGraphic(carouselItem2, "gold", 20);
        applyGraphic(carouselItem3, "loses", 20);
        applyGraphic(carouselItem4, "military_actions", 20);
        applyGraphic(carouselItem5, "diplomacy", 20);
        applyMenuIcon(miComercio, "gold");
        applyMenuIcon(miSanciones, "loses");
        applyMenuIcon(miConflictos, "military_actions");
        applyMenuIcon(miAsamblea, "diplomacy");
        backButton.setOnAction(e -> goBack());

        if (carouselItem1 != null) {
            carouselItem1.setCursor(Cursor.HAND);
            carouselItem1.setTooltip(new Tooltip("Asamblea General"));
            carouselItem1.setOnMouseClicked(e -> openAssembly());
        }
        if (carouselItem5 != null) {
            carouselItem5.setCursor(Cursor.HAND);
            carouselItem5.setTooltip(new Tooltip("Resoluciones vigentes"));
            carouselItem5.setOnMouseClicked(e -> cargarResoluciones());
        }

        cargarResoluciones();
    }

    private void applyGraphic(Label target, String iconKey, double size) {
        if (target == null) return;
        Image img = loadImages.getIcon(iconKey);
        if (img == null) return;
        ImageView view = new ImageView(img);
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        target.setGraphic(view);
    }

    private void applyMenuIcon(MenuItem item, String iconKey) {
        if (item == null) return;
        Image img = loadImages.getIcon(iconKey);
        if (img == null) return;
        ImageView view = new ImageView(img);
        view.setFitWidth(16);
        view.setFitHeight(16);
        view.setPreserveRatio(true);
        item.setGraphic(view);
    }

    private void cargarResoluciones() {
        if (resolutionList == null) return;
        resolutionList.getChildren().clear();

        unitedNationsQueries queries = new unitedNationsQueries(DatabaseConnection.getInstance().getConnection());

        for (unitedNationsQueries.TradeAgreement agreement : queries.getActiveTradeAgreements()) {
            String recurso = agreement.resourceName() == null ? "sin recurso fijado" : agreement.resourceName();
            String cuota = agreement.agreement() == null
                    ? "cuota no definida"
                    : String.format("%.0f %%", agreement.agreement());
            resolutionList.getChildren().add(buildRow(
                    "gold",
                    "Tratado comercial",
                    agreement.firstCountryName() + " ↔ " + agreement.secondCountryName()
                            + " · " + recurso + " · " + cuota,
                    "Ver comercio internacional"));
        }

        for (unitedNationsQueries.Sanction sanction : queries.getActiveSanctions()) {
            resolutionList.getChildren().add(buildRow(
                    "loses",
                    "Sanción",
                    sanction.countryName() + " · "
                            + (sanction.punisherName() == null ? "comunidad internacional" : sanction.punisherName())
                            + " · " + sanction.reason(),
                    "Ver sanciones"));
        }

        for (unitedNationsQueries.Conflict conflict : queries.getActiveConflicts()) {
            int participantes = conflict.participants().size();
            resolutionList.getChildren().add(buildRow(
                    "military_actions",
                    "Conflicto",
                    conflict.conflictName() + " · " + conflict.status()
                            + " · " + participantes + " participantes",
                    "Ver conflictos"));
        }

        if (resolutionList.getChildren().isEmpty()) {
            Label vacio = new Label("No hay tratados, sanciones ni conflictos registrados.");
            vacio.getStyleClass().add("lista-vacia");
            vacio.setWrapText(true);
            resolutionList.getChildren().add(vacio);
        }
    }

    private HBox buildRow(String iconKey, String categoria, String detalle, String tooltip) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-dato");
        row.setCursor(Cursor.HAND);
        Tooltip.install(row, new Tooltip(tooltip));

        Image img = loadImages.getIcon(iconKey);
        if (img != null) {
            ImageView view = new ImageView(img);
            view.setFitWidth(20);
            view.setFitHeight(20);
            view.setPreserveRatio(true);
            row.getChildren().add(view);
        }

        Label categoriaLabel = new Label(categoria);
        categoriaLabel.getStyleClass().add("fila-titulo");
        categoriaLabel.setMinWidth(120);

        Label detalleLabel = new Label(detalle);
        detalleLabel.getStyleClass().add("fila-detalle");
        detalleLabel.setWrapText(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(categoriaLabel, detalleLabel, spacer);

        row.setOnMouseClicked(e -> {
            switch (categoria) {
                case "Tratado comercial" -> openInternationalTrade();
                case "Sanción" -> openSanctions();
                case "Conflicto" -> openConflicts();
                default -> {
                }
            }
        });
        return row;
    }

    @FXML
    public void openAssembly() {
        infoDialog.show(topMenuBar, "Asamblea General", "Votaciones no implementadas",
                "La Asamblea General y el Consejo de Seguridad todavía no permiten presentar ni votar "
                        + "resoluciones. Actualmente solo se pueden consultar los tratados, sanciones y conflictos "
                        + "que ya existen en la base de datos.");
    }

    @FXML
    public void openInternationalTrade() {
        openWindow("/com/msservices/geopolitik/views/unitedNationsViews/internationalTrade.fxml", "Comercio internacional");
    }

    @FXML
    public void openSanctions() {
        openWindow("/com/msservices/geopolitik/views/unitedNationsViews/sanctionsView.fxml", "Sanciones");
    }

    @FXML
    public void openConflicts() {
        openWindow("/com/msservices/geopolitik/views/unitedNationsViews/conflictsView.fxml", "Conflictos");
    }

    private void openWindow(String path, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            if (topMenuBar != null && topMenuBar.getScene() != null) {
                stage.initOwner(topMenuBar.getScene().getWindow());
            }
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
