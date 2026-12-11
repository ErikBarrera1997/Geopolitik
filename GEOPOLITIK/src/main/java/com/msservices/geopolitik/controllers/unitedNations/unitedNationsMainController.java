package com.msservices.geopolitik.controllers.unitedNations;

import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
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
        backButton.setOnAction(e -> goBack());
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
