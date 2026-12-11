package com.msservices.geopolitik.controllers.unitedNations;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries.TradeAgreement;
import com.msservices.geopolitik.init.loadFlags;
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

import java.util.List;

public class internationalTradeController implements interaction {

    @FXML
    private Label tradeIcon;

    @FXML
    private Label titleLabel;

    @FXML
    private VBox treatyList;

    @FXML
    private Button backButton;

    @FXML
    public void initialize() {
        if (tradeIcon != null) {
            Image img = loadImages.getIcon("gold");
            if (img != null) {
                ImageView iv = new ImageView(img);
                iv.setFitWidth(28);
                iv.setFitHeight(28);
                iv.setPreserveRatio(true);
                tradeIcon.setGraphic(iv);
            }
        }
        backButton.setOnAction(e -> goBack());
        loadTreaties();
    }

    private void loadTreaties() {
        treatyList.getChildren().clear();
        unitedNationsQueries queries = new unitedNationsQueries(DatabaseConnection.getInstance().getConnection());
        List<TradeAgreement> agreements = queries.getActiveTradeAgreements();

        if (agreements.isEmpty()) {
            treatyList.getChildren().add(buildEmptyLabel("No hay tratados comerciales vigentes."));
            return;
        }

        for (TradeAgreement agreement : agreements) {
            treatyList.getChildren().add(buildRow(agreement));
        }
    }

    private HBox buildRow(TradeAgreement agreement) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-tratado");

        row.getChildren().addAll(
                buildFlag(agreement.firstCountryId()),
                buildNameLabel(agreement.firstCountryName()),
                buildIcon(loadImages.getIcon("diplomacy")),
                buildFlag(agreement.secondCountryId()),
                buildNameLabel(agreement.secondCountryName())
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().add(spacer);

        Image resourceIcon = loadImages.getIcon(resourceIconKey(agreement.resourceName()));
        if (resourceIcon != null) {
            row.getChildren().add(buildIcon(resourceIcon));
        }
        if (agreement.resourceName() != null) {
            row.getChildren().add(buildDetailLabel(agreement.resourceName()));
        }
        if (agreement.agreement() != null) {
            row.getChildren().add(buildAgreementLabel(agreement.agreement()));
        }
        return row;
    }

    private ImageView buildFlag(int countryId) {
        ImageView flagView = new ImageView();
        flagView.setFitWidth(24);
        flagView.setFitHeight(16);
        flagView.setPreserveRatio(true);

        var flag = loadFlags.getFlags(countryId);
        if (flag != null) {
            flagView.setImage(new Image(flag.path(), 24, 16, true, true));
        }
        return flagView;
    }

    private ImageView buildIcon(Image icon) {
        ImageView iconView = new ImageView();
        iconView.setFitWidth(20);
        iconView.setFitHeight(20);
        iconView.setPreserveRatio(true);
        if (icon != null) {
            iconView.setImage(icon);
        }
        return iconView;
    }

    private Label buildNameLabel(String name) {
        Label label = new Label(name == null ? "" : name);
        label.getStyleClass().add("nombre-fila");
        return label;
    }

    private Label buildDetailLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("detalle-fila");
        return label;
    }

    private Label buildAgreementLabel(double agreement) {
        Label label = new Label("Acuerdo firmado por el " + String.format("%.0f%%", agreement));
        label.getStyleClass().add("dato-fila");
        return label;
    }

    private Label buildEmptyLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("lista-vacia");
        return label;
    }

    private String resourceIconKey(String resourceName) {
        if (resourceName == null) {
            return null;
        }
        return switch (resourceName) {
            case "Agrícultura", "Agricultura" -> "farming";
            case "Petróleo" -> "oil";
            case "Industria" -> "industry";
            case "Madera" -> "wood";
            case "Gas natural" -> "gas";
            case "Pesca" -> "fishing";
            case "Oro" -> "gold";
            case "Uranio" -> "uranium";
            case "Acero" -> "steel";
            case "Electricidad", "electricidad" -> "electricity";
            case "Dinero" -> "money";
            default -> null;
        };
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
