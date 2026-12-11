package com.msservices.geopolitik.controllers.unitedNations;

import com.msservices.geopolitik.init.loadFlags;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class sanctionReasonController implements interaction {

    @FXML
    private Label iconFlag;

    @FXML
    private Label countryNameLabel;

    @FXML
    private Label punisherLabel;

    @FXML
    private Label reasonLabel;

    @FXML
    private Button backButton;

    @FXML
    public void initialize() {
        backButton.setOnAction(e -> goBack());
    }

    public void setSanctionData(int countryId, String countryName, String punisherName, String reason) {
        countryNameLabel.setText(countryName == null ? "" : countryName);

        String punisher = punisherName == null ? "la comunidad internacional" : punisherName;
        punisherLabel.setText("Sancionado por " + punisher);

        reasonLabel.setText(reason == null || reason.isBlank() ? "Sin detalles" : reason);

        var flag = loadFlags.getFlags(countryId);
        if (flag != null) {
            iconFlag.setStyle("-fx-background-image: url('" + flag.path() + "'); -fx-background-size: cover; -fx-background-repeat: no-repeat; -fx-background-position: center;");
        }
    }

    @Override
    public void goBack() {
        if (backButton != null && backButton.getScene() != null) {
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.close();
        }
    }

    @Override
    public void goAhead() {
    }
}
