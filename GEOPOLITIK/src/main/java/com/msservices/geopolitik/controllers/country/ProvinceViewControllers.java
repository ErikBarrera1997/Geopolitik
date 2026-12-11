package com.msservices.geopolitik.controllers.country;

import com.msservices.geopolitik.controllers.combat.AttackController;
import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.provinceQueries.ProvinceData;
import com.msservices.geopolitik.connection.queries.defenseQueries.ProvinceDefense;
import com.msservices.geopolitik.connection.queries.defenseQueries;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.functions.iconHelper;
import com.msservices.geopolitik.init.loadFlags;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

public class ProvinceViewControllers implements interaction {

    @FXML private ImageView iconHeaderProvincia;
    @FXML private ImageView iconPoblacion;
    @FXML private ImageView iconPIB;
    @FXML private ImageView iconSoberania;
    @FXML private Label lblNombreProvincia;
    @FXML private Label valorPoblacion;
    @FXML private Label valorPIB;
    @FXML private Label valorSoberania;
    @FXML private VBox listaRecursos;
    @FXML private Button lockDefensas;
    @FXML private ScrollPane defenseScroll;
    @FXML private VBox defenseList;
    @FXML private Button botonAcciones;
    @FXML private Button botonAtras;

    private int currentProvinceId;
    private int currentCountryId;
    private String currentCountryName;

    public void setProvinceData(ProvinceData data, String countryName) {
        currentProvinceId = data.getIdProvince();
        currentCountryId = data.getIdCountry();
        currentCountryName = countryName;
        lblNombreProvincia.setText(data.getName());
        valorPoblacion.setText(formatFunctions.formatNumber(data.getTotalCountryPopulation(), 0));
        valorPIB.setText("$" + formatFunctions.formatNumber(data.getTotalCountryIngresos(), 0));
        valorSoberania.setText(countryName);

        var flag = loadFlags.getFlags(currentCountryId);
        if (flag != null && iconSoberania != null) {
            iconSoberania.setImage(new Image(flag.path(), 24, 16, true, true));
        }

        populateResources(data.getResources());
    }

    private void populateResources(Map<String, Integer> resources) {
        listaRecursos.getChildren().clear();
        for (Map.Entry<String, Integer> entry : resources.entrySet()) {
            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("fila-dato");

            Image resourceIcon = resolveResourceIcon(entry.getKey());
            if (resourceIcon != null) {
                ImageView iv = new ImageView(resourceIcon);
                iv.setFitWidth(18);
                iv.setFitHeight(18);
                iv.setPreserveRatio(true);
                row.getChildren().add(iv);
            }

            Label nameLabel = new Label(entry.getKey() + ": " + formatFunctions.formatNumber(entry.getValue(), 0));
            row.getChildren().add(nameLabel);
            listaRecursos.getChildren().add(row);
        }
    }

    private Image resolveResourceIcon(String resourceName) {
        if (resourceName == null) return null;
        String key = switch (resourceName.toLowerCase()) {
            case "petróleo" -> "oil";
            case "gas natural" -> "gas";
            case "madera" -> "wood";
            case "pesca" -> "fishing";
            case "uranio" -> "uranium";
            case "oro" -> "gold";
            case "agricultura", "agrícultura" -> "farming";
            case "acero" -> "steel";
            case "industria" -> "industry";
            case "electricidad" -> "electricity";
            case "dinero" -> "money";
            default -> null;
        };
        return key != null ? loadImages.getIcon(key) : null;
    }

    private void unlockDefenses() {
        lockDefensas.setGraphic(iconHelper.createVectorIcon(iconHelper.SVG_UNLOCK, 14, Color.web("#9fd88a")));
        lockDefensas.setText("Defensas visibles");
        lockDefensas.setDisable(true);
        defenseScroll.setVisible(true);
        defenseScroll.setManaged(true);
        loadDefenses();
        if (defenseScroll.getScene() != null && defenseScroll.getScene().getWindow() != null) {
            defenseScroll.getScene().getWindow().sizeToScene();
        }
    }

    private void loadDefenses() {
        defenseQueries queries = new defenseQueries(DatabaseConnection.getInstance().getConnection());
        List<ProvinceDefense> defenses = queries.getProvinceDefenses(currentProvinceId);

        defenseList.getChildren().clear();
        for (ProvinceDefense d : defenses) {
            addDefenseRow(d);
        }
    }

    private void addDefenseRow(ProvinceDefense defense) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-dato");

        Image weaponImg = loadImages.getWeaponImage(defense.weaponName());
        if (weaponImg != null) {
            ImageView iv = new ImageView(weaponImg);
            iv.setFitWidth(20);
            iv.setFitHeight(20);
            iv.setPreserveRatio(true);
            row.getChildren().add(iv);
        }

        Label label = new Label(defense.weaponName() + ": " + formatFunctions.formatNumber(defense.quantity(), 0));
        row.getChildren().add(label);
        defenseList.getChildren().add(row);
    }

    private void openCombatView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/combatViews/combatView.fxml"));
            Parent root = loader.load();
            AttackController controller = loader.getController();
            controller.setCountryData(currentCountryId, currentCountryName);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(botonAcciones.getScene().getWindow());
            stage.setTitle("Acciones militares");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void goBack() {
        Stage stage = (Stage) botonAtras.getScene().getWindow();
        stage.close();
    }

    @Override
    public void goAhead() {
    }

    @FXML
    public void initialize() {
        if (iconHeaderProvincia != null) {
            iconHeaderProvincia.setImage(loadImages.getIcon("provinces"));
        }
        if (iconPoblacion != null) {
            iconPoblacion.setImage(loadImages.getIcon("population"));
        }
        if (iconPIB != null) {
            iconPIB.setImage(loadImages.getIcon("money"));
        }
        if (iconSoberania != null) {
            iconSoberania.setImage(loadImages.getIcon("provinces"));
        }
        if (lockDefensas != null) {
            lockDefensas.setGraphic(iconHelper.createVectorIcon(iconHelper.SVG_LOCK, 14, Color.web("#f0ead0")));
            lockDefensas.setOnAction(e -> unlockDefenses());
        }
        botonAtras.setOnAction(e -> goBack());
        botonAcciones.setOnAction(e -> openCombatView());
    }
}
