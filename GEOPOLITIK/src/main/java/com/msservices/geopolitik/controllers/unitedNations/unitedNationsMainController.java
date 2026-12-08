package com.msservices.geopolitik.controllers.unitedNations;

import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class unitedNationsMainController implements interaction {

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
        backButton.setOnAction(e -> goBack());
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
