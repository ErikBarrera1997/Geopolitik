package com.msservices.geopolitik.controllers.warMinister;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.defenseQueries.ArmyUnit;
import com.msservices.geopolitik.connection.queries.weaponQueries;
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
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class militaryReportController implements interaction {

    @FXML private Label reportIcon;
    @FXML private VBox reportsList;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        backButton.setOnAction(e -> goBack());
        applyEmblem();
    }

    public void setCountryId(int countryId) {
        weaponQueries queries = new weaponQueries(DatabaseConnection.getInstance().getConnection());
        List<ArmyUnit> army = queries.getArmy(countryId);

        reportsList.getChildren().clear();

        if (army.isEmpty()) {
            Label empty = new Label("Sin reportes disponibles");
            empty.getStyleClass().add("texto-dato");
            reportsList.getChildren().add(empty);
            return;
        }

        for (ArmyUnit unit : army) {
            reportsList.getChildren().add(buildReportRow(unit));
        }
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

    private HBox buildReportRow(ArmyUnit unit) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-reporte");

        Image image = loadImages.getWeaponImage(unit.name());
        if (image != null) {
            ImageView view = new ImageView(image);
            view.setFitWidth(32);
            view.setFitHeight(32);
            view.setPreserveRatio(true);
            row.getChildren().add(view);
        }

        Label name = new Label(unit.name());
        name.getStyleClass().add("report-name");

        Label detail = new Label(branchName(unit.type()) + "  |  "
                + elementsText(unit.totalQuantity())
                + "  |  Moral " + formatFunctions.formatNumber(unit.avgMorale(), 0) + " %");
        detail.getStyleClass().add("report-detail");

        VBox text = new VBox(2, name, detail);
        row.getChildren().add(text);
        return row;
    }

    private String elementsText(int elements) {
        return formatFunctions.formatNumber(elements, 0) + (elements == 1 ? " elemento" : " elementos");
    }

    private String branchName(String branch) {
        return switch (branch) {
            case "tierra" -> "Ejército";
            case "aire" -> "Fuerza aérea";
            case "mar" -> "Marina de guerra";
            default -> "Otras fuerzas";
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
