package com.msservices.geopolitik.controllers.diplomacy;

import com.msservices.geopolitik.i18n.I18n;
import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.diplomacyQueries.CountryDiplomacyStatus;
import com.msservices.geopolitik.connection.queries.diplomacyQueries;
import com.msservices.geopolitik.init.loadFlags;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RelacionesController implements interaction {

    @FXML private ImageView iconSuperior;
    @FXML private VBox listaAliados;
    @FXML private VBox listaEnemigos;
    @FXML private VBox listaEstado;
    @FXML private Button botonAtras;

    private int countryId;

    @FXML
    public void initialize() {
        botonAtras.setOnAction(e -> goBack());
    }

    public void setCountryId(int countryId) {
        this.countryId = countryId;

        Image flagImg = loadFlag(countryId);
        if (flagImg != null) {
            iconSuperior.setImage(flagImg);
        }

        diplomacyQueries spy = new diplomacyQueries(DatabaseConnection.getInstance().getConnection());
        CountryDiplomacyStatus status = spy.getCountryDiplomacyStatus(countryId);
        if (status == null) return;

        listaAliados.getChildren().clear();
        listaEnemigos.getChildren().clear();
        listaEstado.getChildren().clear();

        if (status.alliedName() != null) {
            listaAliados.getChildren().add(buildCountryRow(status.alliedId(), status.alliedName()));
        }

        if (status.enemyName() != null) {
            listaEnemigos.getChildren().add(buildCountryRow(status.enemyId(), status.enemyName()));
        }
        if (status.warName() != null) {
            listaEnemigos.getChildren().add(buildCountryRow(status.warId(), status.warName()));
        }

        if (status.peaceName() != null) {
            listaEstado.getChildren().add(buildStatusRow("diplomacy.status.peace", status.peaceId(), status.peaceName()));
        }
        if (status.neutralName() != null) {
            listaEstado.getChildren().add(buildStatusRow("diplomacy.status.neutral", status.neutralId(), status.neutralName()));
        }
        if (status.vassalName() != null) {
            listaEstado.getChildren().add(buildStatusRow("diplomacy.status.vassal", status.vassalId(), status.vassalName()));
        }
        if (status.tradeName() != null) {
            listaEstado.getChildren().add(buildStatusRow("diplomacy.status.trade", status.tradeId(), status.tradeName()));
        }
        if (status.militaryName() != null) {
            listaEstado.getChildren().add(buildStatusRow("diplomacy.status.military", status.militaryId(), status.militaryName()));
        }
    }

    private HBox buildCountryRow(int countryId, String countryName) {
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

    private HBox buildStatusRow(String relation, int countryId, String countryName) {
        Label relationLabel = new Label(I18n.text(relation) + ":");
        relationLabel.setStyle("-fx-text-fill: #1a3a1a; -fx-font-size: 12px; -fx-font-weight: bold;");

        ImageView flagView = new ImageView();
        flagView.setFitWidth(24);
        flagView.setFitHeight(16);
        var f = loadFlags.getFlags(countryId);
        if (f != null) {
            flagView.setImage(new Image(f.path(), 24, 16, true, true));
        }

        Label nameLabel = new Label(countryName);
        nameLabel.setStyle("-fx-text-fill: #1a3a1a; -fx-font-size: 13px;");

        HBox row = new HBox(8, relationLabel, flagView, nameLabel);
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

    @Override
    public void goBack() {
        if (botonAtras != null && botonAtras.getScene() != null) {
            Stage stage = (Stage) botonAtras.getScene().getWindow();
            stage.close();
        }
    }

    @Override
    public void goAhead() {
    }
}
