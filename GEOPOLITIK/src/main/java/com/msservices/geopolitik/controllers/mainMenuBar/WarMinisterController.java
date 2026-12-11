package com.msservices.geopolitik.controllers.mainMenuBar;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.defenseQueries.ArmyUnit;
import com.msservices.geopolitik.connection.queries.weaponQueries;
import com.msservices.geopolitik.functions.formatFunctions;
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
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class WarMinisterController implements interaction {

    @FXML private ImageView iconSuperior;
    @FXML private ImageView iconArmasBanner;
    @FXML private ImageView iconReclutamiento;
    @FXML private ImageView iconProduccion;
    @FXML private ImageView iconProhibidas;
    @FXML private VBox listaEjercito;
    @FXML private VBox listaAerea;
    @FXML private VBox listaMarina;
    @FXML private Button botonAtras;

    private HBox lastSelected;

    @FXML
    public void initialize() {
        if (iconArmasBanner != null) {
            iconArmasBanner.setImage(loadImages.getIcon("weapons"));
        }
        if (iconReclutamiento != null) {
            iconReclutamiento.setImage(loadImages.getIcon("barracks"));
        }
        if (iconProduccion != null) {
            iconProduccion.setImage(loadImages.getIcon("weapons_factory"));
        }
        if (iconProhibidas != null) {
            iconProhibidas.setImage(loadImages.getIcon("missiles_site"));
        }
        botonAtras.setOnAction(e -> goBack());
    }

    public void setCountryId(int countryId) {
        var flag = loadFlags.getFlags(countryId);
        if (flag != null && iconSuperior != null) {
            iconSuperior.setImage(new Image(flag.path(), 72, 44, true, true));
        }

        weaponQueries queries = new weaponQueries(DatabaseConnection.getInstance().getConnection());
        List<ArmyUnit> army = queries.getArmy(countryId);

        listaEjercito.getChildren().clear();
        listaAerea.getChildren().clear();
        listaMarina.getChildren().clear();

        for (ArmyUnit unit : army) {
            HBox row = buildArmyRow(unit);
            switch (unit.type()) {
                case "tierra" -> listaEjercito.getChildren().add(row);
                case "aire" -> listaAerea.getChildren().add(row);
                case "mar" -> listaMarina.getChildren().add(row);
                default -> System.out.println("Tipo de arma no reconocido: " + unit.type());
            }
        }
    }

    private HBox buildArmyRow(ArmyUnit unit) {
        Image img = loadImages.getWeaponImage(unit.name());
        if (img == null) {
            img = loadImages.getIcon("weapons");
        }

        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("arma-fila");

        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(24);
            iv.setFitHeight(24);
            iv.setPreserveRatio(true);
            HBox.setHgrow(iv, Priority.NEVER);
            row.getChildren().add(iv);
        }

        row.getChildren().add(buildArmyLabel(unit));
        row.setOnMouseClicked(e -> selectRow(row));
        return row;
    }

    private Label buildArmyLabel(ArmyUnit unit) {
        String text = unit.name()
                + "  |  Elementos: " + formatFunctions.formatNumber(unit.totalQuantity(), 0)
                + "  |  Moral: " + formatFunctions.formatNumber(unit.avgMorale(), 0);
        Label label = new Label(text);
        label.getStyleClass().add("arma-fila-texto");
        label.setWrapText(true);
        return label;
    }

    private void selectRow(HBox row) {
        if (lastSelected != null) {
            lastSelected.getStyleClass().remove("arma-fila-selected");
        }
        row.getStyleClass().add("arma-fila-selected");
        lastSelected = row;
    }

    @Override
    public void goBack() {
        Stage stage = (Stage) botonAtras.getScene().getWindow();
        stage.close();
    }

    @Override
    public void goAhead() {
    }
}
