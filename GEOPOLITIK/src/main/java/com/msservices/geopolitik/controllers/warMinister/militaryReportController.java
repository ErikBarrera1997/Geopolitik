package com.msservices.geopolitik.controllers.warMinister;

import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class militaryReportController implements interaction {

    @FXML private Label reportIcon;
    @FXML private VBox reportsList;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        backButton.setOnAction(e -> goBack());
        applyEmblem();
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

    @Override
    public void goBack() {
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.close();
    }

    @Override
    public void goAhead() {
    }
}
