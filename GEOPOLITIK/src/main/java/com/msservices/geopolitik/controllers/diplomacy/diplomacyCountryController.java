package com.msservices.geopolitik.controllers.diplomacy;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.diplomacyQueries.CountryDiplomacyStatus;
import com.msservices.geopolitik.connection.queries.diplomacyQueries;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries;
import com.msservices.geopolitik.functions.infoDialog;
import com.msservices.geopolitik.init.loadFlags;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;

public class diplomacyCountryController implements interaction {

    @FXML private ImageView iconSuperior;
    @FXML private ImageView iconDiplomaciaHeader;
    @FXML private ImageView iconNoAgresion;
    @FXML private ImageView iconComercio;
    @FXML private ImageView iconAlianza;
    @FXML private ImageView iconEspacioAereo;
    @FXML private ImageView iconApoyoEco;
    @FXML private ImageView iconApoyoMil;
    @FXML private ImageView iconUltimatum;
    @FXML private VBox listaSucesos;
    @FXML private VBox listaAliados;
    @FXML private VBox listaEnemigos;
    @FXML private Button botonStatus;
    @FXML private VBox listaDiplomacia;
    @FXML private Button botonAtras;

    private static final int COUNTRY_ID = 11;

    private CountryDiplomacyStatus status;

    @FXML
    public void initialize() {
        cargarIconosAcciones();
        botonAtras.setOnAction(e -> goBack());
        botonStatus.setOnAction(e -> onStatusClick());
        if (botonStatus != null) {
            botonStatus.setTooltip(new javafx.scene.control.Tooltip(
                    "Ver el resumen completo de relaciones exteriores"));
        }
        loadData();

        if (listaDiplomacia != null) {
            listaDiplomacia.getChildren().forEach(node -> {
                if (node instanceof HBox hbox) {
                    hbox.setCursor(Cursor.HAND);
                    hbox.setOnMouseClicked(e -> openTradeView(getRowText(hbox)));
                }
            });
        }
    }

    private void cargarIconosAcciones() {
        if (iconDiplomaciaHeader != null) iconDiplomaciaHeader.setImage(loadImages.getIcon("diplomacy"));
        if (iconNoAgresion != null) iconNoAgresion.setImage(loadImages.getIcon("diplomacy"));
        if (iconComercio != null) iconComercio.setImage(loadImages.getIcon("gold"));
        if (iconAlianza != null) iconAlianza.setImage(loadImages.getIcon("military_actions"));
        if (iconEspacioAereo != null) iconEspacioAereo.setImage(loadImages.getIcon("airdome"));
        if (iconApoyoEco != null) iconApoyoEco.setImage(loadImages.getIcon("money"));
        if (iconApoyoMil != null) iconApoyoMil.setImage(loadImages.getIcon("weapons"));
        if (iconUltimatum != null) iconUltimatum.setImage(loadImages.getIcon("missiles_site"));
    }

    private String getRowText(HBox row) {
        for (javafx.scene.Node node : row.getChildren()) {
            if (node instanceof Label label) {
                return label.getText();
            }
        }
        return "";
    }

    private void loadData() {
        Image flagImg = loadFlag(COUNTRY_ID);
        if (flagImg != null) {
            iconSuperior.setImage(flagImg);
        }

        diplomacyQueries spy = new diplomacyQueries(DatabaseConnection.getInstance().getConnection());
        status = spy.getCountryDiplomacyStatus(COUNTRY_ID);
        if (status == null) return;

        listaAliados.getChildren().clear();
        listaEnemigos.getChildren().clear();

        if (status.alliedName() != null) {
            HBox alliedRow = buildRow(status.alliedId(), status.alliedName());
            alliedRow.setCursor(Cursor.HAND);
            alliedRow.setOnMouseClicked(e -> openDiplomacyActions(status.alliedId(), status.alliedName(), true));
            listaAliados.getChildren().add(alliedRow);
        } else {
            listaAliados.getChildren().add(buildEmptyLabel("Sin aliados registrados"));
        }

        if (status.enemyName() != null) {
            HBox enemyRow = buildRow(status.enemyId(), status.enemyName());
            enemyRow.setCursor(Cursor.HAND);
            enemyRow.setOnMouseClicked(e -> openDiplomacyActions(status.enemyId(), status.enemyName(), false));
            listaEnemigos.getChildren().add(enemyRow);
        }
        if (status.warName() != null) {
            HBox warRow = buildRow(status.warId(), status.warName());
            warRow.setCursor(Cursor.HAND);
            warRow.setOnMouseClicked(e -> openDiplomacyActions(status.warId(), status.warName(), false));
            listaEnemigos.getChildren().add(warRow);
        }
        if (listaEnemigos.getChildren().isEmpty()) {
            listaEnemigos.getChildren().add(buildEmptyLabel("Sin enemigos registrados"));
        }

        cargarSucesos();
    }

    private Label buildEmptyLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("texto-dato");
        return label;
    }

    private void cargarSucesos() {
        if (listaSucesos == null) return;
        listaSucesos.getChildren().clear();

        unitedNationsQueries un = new unitedNationsQueries(DatabaseConnection.getInstance().getConnection());
        for (unitedNationsQueries.TradeAgreement agreement : un.getActiveTradeAgreements()) {
            if (agreement.firstCountryId() != COUNTRY_ID && agreement.secondCountryId() != COUNTRY_ID) {
                continue;
            }
            String socio = agreement.firstCountryId() == COUNTRY_ID
                    ? agreement.secondCountryName()
                    : agreement.firstCountryName();
            listaSucesos.getChildren().add(buildSucesoRow(
                    loadImages.getIcon("gold"),
                    "Acuerdo comercial con " + socio
                            + (agreement.resourceName() == null ? "" : " sobre " + agreement.resourceName())));
        }

        for (unitedNationsQueries.Sanction sanction : un.getActiveSanctions()) {
            if (sanction.countryId() != COUNTRY_ID) {
                continue;
            }
            listaSucesos.getChildren().add(buildSucesoRow(
                    loadImages.getIcon("black_market"),
                    "Sanción impuesta por " + (sanction.punisherName() == null ? "la comunidad internacional" : sanction.punisherName())
                            + ": " + sanction.reason()));
        }

        if (status != null && status.warName() != null) {
            listaSucesos.getChildren().add(buildSucesoRow(
                    loadImages.getIcon("weapons"), "Conflicto activo con " + status.warName()));
        }

        if (listaSucesos.getChildren().isEmpty()) {
            listaSucesos.getChildren().add(buildEmptyLabel(
                    "Sin sucesos diplomáticos registrados. El historial aparecerá cuando se generen eventos."));
        }
    }

    private HBox buildSucesoRow(javafx.scene.image.Image image, String text) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("hbox-fila");

        if (image != null) {
            ImageView view = new ImageView(image);
            view.setFitWidth(18);
            view.setFitHeight(18);
            view.setPreserveRatio(true);
            row.getChildren().add(view);
        }

        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("texto-dato");
        row.getChildren().add(label);
        return row;
    }

    private HBox buildRow(int countryId, String countryName) {
        ImageView flagView = new ImageView();
        flagView.setFitWidth(24);
        flagView.setFitHeight(16);
        var f = loadFlags.getFlags(countryId);
        if (f != null) {
            flagView.setImage(new Image(f.path(), 24, 16, true, true));
        }

        Label nameLabel = new Label(countryName);
        nameLabel.setStyle("-fx-text-fill: #1a3a1a; -fx-font-size: 13px;");

        HBox row = new HBox(8, flagView, nameLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-pais");
        return row;
    }

    private Image loadFlag(int countryId) {
        var f = loadFlags.getFlags(countryId);
        if (f != null) {
            return new Image(f.path(), 120, 60, true, true);
        }
        return null;
    }

    private void onStatusClick() {
        if (status == null) {
            infoDialog.show(botonStatus, "Status quo", "Sin datos diplomáticos",
                    "No se pudo recuperar el estado de las relaciones exteriores.");
            return;
        }

        StringBuilder resumen = new StringBuilder();
        resumen.append("Aliado principal: ").append(status.alliedName() == null ? "ninguno" : status.alliedName()).append('\n');
        resumen.append("Enemigo principal: ").append(status.enemyName() == null ? "ninguno" : status.enemyName()).append('\n');
        resumen.append("Conflicto activo: ").append(status.warName() == null ? "ninguno" : status.warName());

        infoDialog.show(botonStatus, "Status quo", "Relaciones exteriores de Israel", resumen.toString());
    }

    @Override
    public void goBack() {
        Stage stage = (Stage) botonAtras.getScene().getWindow();
        stage.close();
    }

    @Override
    public void goAhead() {
    }

    private void openDiplomacyActions(int countryId, String countryName, boolean allied) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/diplomacyViews/diplomacyActions.fxml"));
            Parent root = loader.load();
            diplomacyActionsController controller = loader.getController();
            controller.setContext(countryId, countryName, allied);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            if (botonAtras != null && botonAtras.getScene() != null) {
                stage.initOwner(botonAtras.getScene().getWindow());
            }
            stage.setTitle("Acciones diplomáticas - " + countryName);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openTradeView(String actionName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/diplomacyViews/tradeView.fxml"));
            Parent root = loader.load();
            treatyController controller = loader.getController();
            controller.setCountryData(COUNTRY_ID, COUNTRY_ID, actionName);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            if (botonAtras != null && botonAtras.getScene() != null) {
                stage.initOwner(botonAtras.getScene().getWindow());
            }
            stage.setTitle(actionName);
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


