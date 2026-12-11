package com.msservices.geopolitik.controllers.diplomacy;

import com.msservices.geopolitik.i18n.I18n;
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
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class cancelTreatyController implements interaction {

    private static final String COMMERCIAL_ACTION = "diplomacy.action.breakCommercial";
    private static final String MILITARY_ACTION = "diplomacy.action.breakMilitary";

    @FXML
    private Label titleLabel;

    @FXML
    private Label flag1;

    @FXML
    private Label flag2;

    @FXML
    private Label optionIcon;

    @FXML
    private Label infoLabel;

    @FXML
    private VBox conflictList;

    @FXML
    private Button acceptButton;

    @FXML
    private Button rejectButton;

    @FXML
    public void initialize() {
        if (rejectButton != null) {
            rejectButton.setOnAction(e -> goBack());
        }
    }

    public void setContext(int sourceCountryId, int targetCountryId, String countryName, String action) {
        boolean commercial = COMMERCIAL_ACTION.equals(action);
        String type = I18n.text(commercial ? "diplomacy.commercial" : "diplomacy.military");
        String target = countryName == null || countryName.isBlank()
                ? I18n.text("diplomacy.selectedCountry")
                : countryName;

        titleLabel.setText(I18n.text(
                commercial ? "diplomacy.breakCommercial.title" : "diplomacy.breakMilitary.title"));
        infoLabel.setText(I18n.format(
                commercial ? "diplomacy.breakCommercial.info" : "diplomacy.breakMilitary.info", target));

        applyFlag(flag1, sourceCountryId);
        applyFlag(flag2, targetCountryId);

        Image icon = loadImages.getIcon("diplomacy");
        if (icon != null) {
            ImageView view = new ImageView(icon);
            view.setFitWidth(50);
            view.setFitHeight(50);
            view.setPreserveRatio(true);
            optionIcon.setGraphic(view);
        }

        conflictList.getChildren().clear();
        conflictList.getChildren().add(buildRow(
                I18n.format("diplomacy.allianceWith", type, target)));
    }

    private HBox buildRow(String text) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-accion");

        Image icon = loadImages.getIcon("diplomacy");
        if (icon != null) {
            ImageView view = new ImageView(icon);
            view.setFitWidth(18);
            view.setFitHeight(18);
            view.setPreserveRatio(true);
            row.getChildren().add(view);
        }

        row.getChildren().add(new Label(text));
        return row;
    }

    private void applyFlag(Label label, int countryId) {
        var f = loadFlags.getFlags(countryId);
        if (f != null) {
            label.setStyle("-fx-background-image: url('" + f.path() + "'); -fx-background-size: cover; -fx-background-repeat: no-repeat; -fx-background-position: center;");
        }
    }

    @Override
    public void goBack() {
        if (rejectButton != null && rejectButton.getScene() != null) {
            Stage stage = (Stage) rejectButton.getScene().getWindow();
            stage.close();
        }
    }

    @Override
    public void goAhead() {
    }
}
