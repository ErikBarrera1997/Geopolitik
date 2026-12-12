package com.msservices.geopolitik.controllers.weapons;

import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.functions.infoDialog;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.init.loadWeapons;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.ArrayList;
import java.util.List;

public class WeaponsMarketControllers implements interaction {

    @FXML
    private ImageView imagenIcono;

    @FXML
    private ImageView imagenArma;

    @FXML
    private Label etiquetaTexto;

    @FXML
    private FlowPane gridArmas;

    @FXML
    private ScrollPane scrollArmas;

    @FXML
    private Slider sliderCantidad;

    @FXML
    private TextField campoCantidad;

    @FXML
    private Button botonComprar;

    @FXML
    private Button botonNegro;

    @FXML
    private Button botonRegresar;

    @FXML
    private Button botonCantidad;

    @FXML
    private VBox cantidadPanel;

    private int selectedWeaponIndex = -1;

    private final List<Integer> cartIndices = new ArrayList<>();
    private final List<Integer> cartQtys = new ArrayList<>();

    private Stage cantidadStage;
    private Slider popupSlider;
    private TextField popupCampo;

    @FXML
    public void initialize() {
        if (imagenIcono != null) {
            imagenIcono.setImage(loadImages.getIcon("weapons"));
        }
        if (imagenArma != null) {
            imagenArma.setImage(loadImages.getIcon("ammo"));
        }
        if (botonNegro != null) {
            Image blackMarketImg = loadImages.getIcon("black_market");
            if (blackMarketImg != null) {
                ImageView iv = new ImageView(blackMarketImg);
                iv.setFitWidth(18);
                iv.setFitHeight(18);
                iv.setPreserveRatio(true);
                botonNegro.setGraphic(iv);
            }
            botonNegro.setTooltip(new Tooltip(
                    "El mercado negro todavía no está implementado en esta versión"));
            botonNegro.setOnAction(e -> infoDialog.show(botonNegro, "Mercado negro", "Mercado negro no disponible",
                    "El mercado negro (armamento de segunda mano, sobornos y envíos encubiertos) todavía no tiene "
                            + "lógica de compra ni catálogo propio. Por ahora solo está disponible el mercado oficial."));
        }
        gridArmas.getChildren().clear();

        int count = loadWeapons.getWeaponCount();
        for (int i = 0; i < count; i++) {
            VBox tile = createWeaponTile(i);
            gridArmas.getChildren().add(tile);
        }

        gridArmas.widthProperty().addListener((obs, old, val) -> recalcularAnchoTiles());
        gridArmas.parentProperty().addListener((obs, old, val) -> recalcularAnchoTiles());
        gridArmas.sceneProperty().addListener((obs, old, val) -> recalcularAnchoTiles());

        sliderCantidad.valueProperty().addListener((obs, old, val) -> actualizarBotonCantidad());
        campoCantidad.textProperty().addListener((obs, old, val) -> actualizarBotonCantidad());

        botonComprar.setOnAction(e -> onComprarClick());
    }

    private void recalcularAnchoTiles() {
        double availableWidth = gridArmas.getWidth() - 16;
        if (availableWidth <= 0) return;
        int cols = 3;
        double hgap = 8;
        double tileWidth = (availableWidth - (cols - 1) * hgap) / cols;
        for (javafx.scene.Node child : gridArmas.getChildren()) {
            if (child instanceof VBox tile) {
                tile.setPrefWidth(tileWidth);
            }
        }
    }

    private VBox createWeaponTile(int index) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(40);
        imageView.setFitHeight(40);
        imageView.setPreserveRatio(true);

        Image img = loadImages.getWeaponImage(loadWeapons.getWeaponName(index));
        if (img != null) {
            imageView.setImage(img);
        }

        Label nameLabel = new Label(loadWeapons.getWeaponName(index));
        nameLabel.getStyleClass().add("weapon-tile-name");
        nameLabel.setWrapText(true);
        nameLabel.setAlignment(Pos.CENTER);

        Label costLabel = new Label("$" + formatFunctions.formatNumber(loadWeapons.getWeaponCost(index), 0));
        costLabel.getStyleClass().add("weapon-tile-cost");
        costLabel.setAlignment(Pos.CENTER);

        VBox tile = new VBox(5, imageView, nameLabel, costLabel);
        tile.setAlignment(Pos.CENTER);
        tile.setPadding(new Insets(8));
        tile.getStyleClass().add("weapon-tile");

        tile.setOnMouseClicked(e -> {
            selectedWeaponIndex = index;
            String weaponName = loadWeapons.getWeaponName(index);
            etiquetaTexto.setText(weaponName);
            if (imagenArma != null && img != null) {
                imagenArma.setImage(img);
            }
            agregarAlCarrito(index);
            actualizarBotonCantidad();
            for (javafx.scene.Node child : gridArmas.getChildren()) {
                child.getStyleClass().remove("weapon-tile-selected");
                if (!child.getStyleClass().contains("weapon-tile")) {
                    child.getStyleClass().add("weapon-tile");
                }
            }
            tile.getStyleClass().add("weapon-tile-selected");
        });

        return tile;
    }

    private void agregarAlCarrito(int index) {
        int cantidad = (int) sliderCantidad.getValue();
        cartIndices.add(index);
        cartQtys.add(cantidad);
    }

    private void actualizarBotonCantidad() {
        int cantidad = (int) sliderCantidad.getValue();
        botonCantidad.setText("Cantidad: " + cantidad);
    }

    @FXML
    private void onSeleccionarCantidad() {
        if (cantidadStage == null) {
            cantidadStage = new Stage();
            cantidadStage.initModality(Modality.APPLICATION_MODAL);
            cantidadStage.initOwner(botonCantidad.getScene().getWindow());
            cantidadStage.initStyle(StageStyle.UNDECORATED);
            cantidadStage.setTitle("Cantidad");

            VBox root = new VBox(15);
            root.setPadding(new Insets(20));
            root.getStyleClass().add("cantidad-popup");

            Label label = new Label("Cantidad");
            label.getStyleClass().add("subtitulo");

            popupSlider = new Slider(0, 100, sliderCantidad.getValue());
            popupSlider.setPrefWidth(200);

            popupCampo = new TextField(String.valueOf((int) sliderCantidad.getValue()));
            popupCampo.setPrefWidth(64);
            popupCampo.getStyleClass().add("text-field");

            popupSlider.valueProperty().addListener((obs, old, val) -> {
                popupCampo.setText(String.valueOf(val.intValue()));
                sliderCantidad.setValue(val.doubleValue());
                campoCantidad.setText(String.valueOf(val.intValue()));
            });

            popupCampo.textProperty().addListener((obs, old, val) -> {
                try {
                    double v = Double.parseDouble(val);
                    popupSlider.setValue(v);
                    sliderCantidad.setValue(v);
                } catch (NumberFormatException ignored) {}
            });

            HBox row = new HBox(10, popupSlider, popupCampo);
            row.setAlignment(Pos.CENTER_LEFT);

            Button botonAceptar = new Button("Aceptar");
            botonAceptar.getStyleClass().add("boton-comprar");
            botonAceptar.setOnAction(e -> {
                sliderCantidad.setValue(popupSlider.getValue());
                campoCantidad.setText(popupCampo.getText());
                actualizarBotonCantidad();
                if (selectedWeaponIndex >= 0) {
                    agregarAlCarrito(selectedWeaponIndex);
                }
                cantidadStage.close();
            });

            Button botonRegresarPopup = new Button("Regresar");
            botonRegresarPopup.getStyleClass().add("boton-regresar");
            botonRegresarPopup.setOnAction(e -> cantidadStage.close());

            HBox botonera = new HBox(10, botonAceptar, botonRegresarPopup);
            botonera.setAlignment(Pos.CENTER_RIGHT);

            root.getChildren().addAll(label, row, botonera);
            Scene scene = new Scene(root);
            scene.getStylesheets().addAll(
                    getClass().getResource("/com/msservices/geopolitik/styles/theme.css").toExternalForm(),
                    getClass().getResource("/com/msservices/geopolitik/styles/weaponsStyles/weaponsMarketStyles.css").toExternalForm()
            );
            scene.setFill(null);
            cantidadStage.setScene(scene);
        } else {
            popupSlider.setValue(sliderCantidad.getValue());
            popupCampo.setText(String.valueOf((int) sliderCantidad.getValue()));
        }
        cantidadStage.showAndWait();
    }

    @FXML
    private void onComprarClick() {
        if (cartIndices.isEmpty()) {
            infoDialog.show(botonComprar, "Mercado de armas", "El carrito está vacío",
                    "Selecciona uno o varios modelos del catálogo para preparar un pedido.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/weaponsViews/marketConfirmView.fxml"));
            Parent root = loader.load();
            MarketConfirmControllers controller = loader.getController();

            controller.setCartData(
                new ArrayList<>(cartIndices),
                new ArrayList<>(cartQtys),
                1
            );

            Stage stage = new Stage();
            controller.setStage(stage);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(botonComprar.getScene().getWindow());
            stage.initStyle(StageStyle.TRANSPARENT);
            stage.setTitle("Confirmar la compra");

            Scene scene = new Scene(root);
            scene.setFill(null);
            stage.setScene(scene);
            stage.showAndWait();

            if (controller.isResetCart()) {
                cartIndices.clear();
                cartQtys.clear();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void goBack() {
        Stage stage = (Stage) botonRegresar.getScene().getWindow();
        stage.close();
    }

    @Override
    public void goAhead() {
    }
}
