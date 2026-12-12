package com.msservices.geopolitik.controllers.warMinister;

import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class headquartersController implements interaction {

    @FXML private Label headquartersIcon;
    @FXML private Label titleLabel;
    @FXML private ComboBox<String> frontsComboBox;
    @FXML private ComboBox<String> warCouncilComboBox;
    @FXML private VBox situationList;
    @FXML private Label eventIcon;
    @FXML private Label casualtiesValueLabel;
    @FXML private Label enemyCasualtiesValueLabel;
    @FXML private Label detailsLabel;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        backButton.setOnAction(e -> goBack());
        applyEmblem();
    }

    private void applyEmblem() {
        Image image = loadImages.getIcon("barracks");
        if (image == null) {
            return;
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(36);
        view.setFitHeight(36);
        view.setPreserveRatio(true);
        headquartersIcon.setGraphic(view);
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
