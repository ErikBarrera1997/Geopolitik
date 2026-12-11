package com.msservices.geopolitik.controllers.diplomacy;
import com.msservices.geopolitik.GameConstants;

import com.msservices.geopolitik.i18n.I18n;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class diplomacyActionsController implements interaction {

    @FXML
    private VBox actionsList;

    @FXML
    private VBox enemyActionsList;

    @FXML
    private ScrollPane allyScroll;

    @FXML
    private ScrollPane enemyScroll;

    @FXML
    private Button backButton;

    private static final List<String> ALLY_ACTIONS = List.of(
            "diplomacy.action.breakCommercial",
            "diplomacy.action.breakMilitary",
            "diplomacy.action.reviewTreaties",
            "diplomacy.action.requestEconomicAid",
            "diplomacy.action.withdrawEmbassy",
            "diplomacy.action.requestMilitaryAid"
    );

    private static final List<String> ENEMY_ACTIONS = List.of(
            "diplomacy.action.declareWar",
            "diplomacy.action.demandResources",
            "diplomacy.action.requestTruce",
            "diplomacy.action.signPeace",
            "diplomacy.action.withdrawEmbassy"
    );

    private static final int PLAYER_COUNTRY_ID = GameConstants.PLAYER_COUNTRY_ID;
    private static final String WAR_ACTION = "diplomacy.action.declareWar";
    private static final String COMMERCIAL_CANCEL_ACTION = "diplomacy.action.breakCommercial";
    private static final String MILITARY_CANCEL_ACTION = "diplomacy.action.breakMilitary";

    private boolean alliedContext = true;
    private int countryId;
    private String countryName;

    @FXML
    public void initialize() {
        if (backButton != null) {
            backButton.setOnAction(e -> goBack());
        }

        fillList(actionsList, ALLY_ACTIONS);
        fillList(enemyActionsList, ENEMY_ACTIONS);
        applyContext();
    }

    public void setContext(int countryId, String countryName, boolean allied) {
        this.countryId = countryId;
        this.countryName = countryName;
        this.alliedContext = allied;
        applyContext();
    }

    private void applyContext() {
        allyScroll.setVisible(alliedContext);
        allyScroll.setManaged(alliedContext);
        enemyScroll.setVisible(!alliedContext);
        enemyScroll.setManaged(!alliedContext);
    }

    private void fillList(VBox target, List<String> actions) {
        target.getChildren().clear();
        for (String action : actions) {
            target.getChildren().add(buildRow(action));
        }
    }

    private HBox buildRow(String action) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-accion");

        ImageView icon = new ImageView(loadImages.getIcon("diplomacy"));
        icon.setFitWidth(20);
        icon.setFitHeight(20);
        icon.setPreserveRatio(true);
        row.getChildren().add(icon);

        row.getChildren().add(new Label(I18n.text(action)));
        if (WAR_ACTION.equals(action)) {
            row.setOnMouseClicked(e -> openWarDeclaration());
        } else if (COMMERCIAL_CANCEL_ACTION.equals(action) || MILITARY_CANCEL_ACTION.equals(action)) {
            row.setOnMouseClicked(e -> openCancelTreaty(action));
        }
        return row;
    }

    private void openWarDeclaration() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/diplomacyViews/warDeclarationView.fxml"));
            Parent root = loader.load();
            warDeclarationController controller = loader.getController();
            controller.setCountryData(PLAYER_COUNTRY_ID, countryId);

            prepareStage(WAR_ACTION, root).showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openCancelTreaty(String action) {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/diplomacyViews/cancelTreaty.fxml"));
            Parent root = loader.load();
            cancelTreatyController controller = loader.getController();
            controller.setContext(PLAYER_COUNTRY_ID, countryId, countryName, action);

            prepareStage(action, root).showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Stage prepareStage(String title, Parent root) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        if (backButton != null && backButton.getScene() != null) {
            stage.initOwner(backButton.getScene().getWindow());
        }
        String localizedTitle = I18n.text(title);
        stage.setTitle(countryName == null ? localizedTitle : localizedTitle + " - " + countryName);
        stage.setScene(new Scene(root));
        stage.setResizable(false);
        return stage;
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
