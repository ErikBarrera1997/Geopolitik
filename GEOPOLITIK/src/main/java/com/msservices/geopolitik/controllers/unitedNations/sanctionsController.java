package com.msservices.geopolitik.controllers.unitedNations;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries.Sanction;
import com.msservices.geopolitik.init.loadFlags;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;

public class sanctionsController implements interaction {

    @FXML
    private Label sanctionsIcon;

    @FXML
    private Label titleLabel;

    @FXML
    private VBox sanctionList;

    @FXML
    private Button backButton;

    @FXML
    public void initialize() {
        if (sanctionsIcon != null) {
            Image img = loadImages.getIcon("loses");
            if (img != null) {
                ImageView iv = new ImageView(img);
                iv.setFitWidth(28);
                iv.setFitHeight(28);
                iv.setPreserveRatio(true);
                sanctionsIcon.setGraphic(iv);
            }
        }
        backButton.setOnAction(e -> goBack());
        loadSanctions();
    }

    private void loadSanctions() {
        sanctionList.getChildren().clear();
        unitedNationsQueries queries = new unitedNationsQueries(DatabaseConnection.getInstance().getConnection());
        List<Sanction> sanctions = queries.getActiveSanctions();

        if (sanctions.isEmpty()) {
            sanctionList.getChildren().add(buildEmptyLabel("No hay sanciones activas actualmente."));
            return;
        }

        for (Sanction sanction : sanctions) {
            sanctionList.getChildren().add(buildRow(sanction));
        }
    }

    private HBox buildRow(Sanction sanction) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-sancion");
        row.setCursor(Cursor.HAND);

        row.getChildren().addAll(buildFlag(sanction.countryId()), buildNameLabel(sanction.countryName()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row.getChildren().add(spacer);

        String punisher = sanction.punisherName() == null ? "la comunidad internacional" : sanction.punisherName();
        Label punisherLabel = new Label("Sancionado por " + punisher);
        punisherLabel.getStyleClass().add("detalle-fila");
        row.getChildren().add(punisherLabel);

        Label hintLabel = new Label("Ver motivo");
        hintLabel.getStyleClass().add("pista-fila");
        row.getChildren().add(hintLabel);

        row.setOnMouseClicked(e -> openSanctionReason(sanction));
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

    private Label buildNameLabel(String name) {
        Label label = new Label(name == null ? "" : name);
        label.getStyleClass().add("nombre-fila");
        return label;
    }

    private Label buildEmptyLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("lista-vacia");
        return label;
    }

    private void openSanctionReason(Sanction sanction) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/unitedNationsViews/sanctionReasonView.fxml"));
            Parent root = loader.load();
            sanctionReasonController controller = loader.getController();
            controller.setSanctionData(sanction.countryId(), sanction.countryName(), sanction.punisherName(), sanction.reason());

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            if (backButton.getScene() != null) {
                stage.initOwner(backButton.getScene().getWindow());
            }
            stage.setTitle("Motivo de la sanción");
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
