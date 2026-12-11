package com.msservices.geopolitik.controllers.country;

import com.msservices.geopolitik.i18n.I18n;
import com.msservices.geopolitik.controllers.diplomacy.RelacionesController;
import com.msservices.geopolitik.functions.provinceMapFunctions.provinceMap;
import com.msservices.geopolitik.functions.provinceMapFunctions.provinceMapFunctions;
import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.provinceQueries.Province;
import com.msservices.geopolitik.connection.queries.countryQueries;
import com.msservices.geopolitik.connection.queries.countryQueries.CountryDetails;
import com.msservices.geopolitik.connection.queries.provinceQueries.ProvinceData;
import com.msservices.geopolitik.connection.queries.provinceQueries;
import com.msservices.geopolitik.init.loadFlags;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CountryViewControllers implements interaction {

    @FXML private Pane mapaProvincias;
    @FXML private ImageView imagenProvincias;
    @FXML private ImageView bandera;
    @FXML private ImageView icon1;
    @FXML private ImageView icon2;
    @FXML private ImageView icon3;
    @FXML private ImageView icon4;
    @FXML private ImageView icon5;
    @FXML private VBox provincias;
    @FXML private Button botonAtras;
    @FXML private Label lblNombrePais;
    @FXML private Label lblCapital;
    @FXML private Label lblGobierno;
    @FXML private Label lblPoblacion;
    @FXML private Label lblIngresos;

    @FXML private ImageView resaltadoHover;
    @FXML private ImageView resaltadoSeleccion;
    @FXML private Label lblProvinciaMapa;

    private static final int COLOR_HOVER = 0x66FFFFFF;
    private static final int COLOR_SELECCION = 0xE6E0B040;
    private static final double MARGEN_ETIQUETA = 14;

    private int currentCountryId;
    private String currentCountryName;
    private provinceMap mapa;
    private String provinciaHover;
    private final Map<String, HBox> filasProvincia = new HashMap<>();

    public void setCountryData(String countryName, int countryId) {
        this.currentCountryName = countryName;
        this.currentCountryId = countryId;
        lblNombrePais.setText(countryName);
        cargarDatos(countryId);
        cargarMapaProvincias(countryId);
    }

    private void cargarMapaProvincias(int countryId) {
        mapa = provinceMapFunctions.getMap(countryId);
        if (mapa == null) return;
        imagenProvincias.setImage(mapa.getImage());
    }

    @FXML
    private void onMapaProvinciasMoved(MouseEvent event) {
        String provincia = provinciaEn(event);
        imagenProvincias.setCursor(provincia != null ? Cursor.HAND : Cursor.DEFAULT);
        mostrarHover(provincia, true);
        if (provincia != null) {
            moverEtiqueta(event.getX(), event.getY());
        }
    }

    @FXML
    private void onMapaProvinciasExited() {
        mostrarHover(null, false);
    }

    @FXML
    private void onMapaProvinciasClick(MouseEvent event) {
        String provincia = provinciaEn(event);
        if (provincia == null) return;
        seleccionarProvincia(provincia);
        // Provinces drawn on the map but missing from the database only show their name.
        if (filasProvincia.containsKey(provincia)) {
            openProvinceView(provincia, currentCountryId, currentCountryName);
        }
    }

    private String provinciaEn(MouseEvent event) {
        if (mapa == null) return null;
        Bounds bounds = imagenProvincias.getLayoutBounds();
        return mapa.getProvince(event.getX(), event.getY(), bounds.getWidth(), bounds.getHeight());
    }

    private void mostrarHover(String provincia, boolean conEtiqueta) {
        if (!Objects.equals(provincia, provinciaHover)) {
            provinciaHover = provincia;
            resaltadoHover.setImage(provincia != null && mapa != null ? mapa.getHighlight(provincia, COLOR_HOVER) : null);
        }
        if (provincia == null || !conEtiqueta) {
            lblProvinciaMapa.setVisible(false);
            return;
        }
        boolean conDatos = filasProvincia.containsKey(provincia);
        lblProvinciaMapa.setText(conDatos ? provincia : I18n.format("province.noData", provincia));
        lblProvinciaMapa.getStyleClass().remove("sin-datos");
        if (!conDatos) {
            lblProvinciaMapa.getStyleClass().add("sin-datos");
        }
        lblProvinciaMapa.setVisible(true);
    }

    // Places the name next to the cursor, flipping it to the other side near the panel edges.
    private void moverEtiqueta(double x, double y) {
        double ancho = lblProvinciaMapa.prefWidth(-1);
        double alto = lblProvinciaMapa.prefHeight(-1);
        double posX = x + MARGEN_ETIQUETA;
        double posY = y + MARGEN_ETIQUETA;
        if (posX + ancho > mapaProvincias.getWidth()) posX = x - ancho - MARGEN_ETIQUETA / 2;
        if (posY + alto > mapaProvincias.getHeight()) posY = y - alto - MARGEN_ETIQUETA / 2;
        lblProvinciaMapa.resizeRelocate(Math.max(0, posX), Math.max(0, posY), ancho, alto);
    }

    private void seleccionarProvincia(String provincia) {
        if (mapa != null) {
            resaltadoSeleccion.setImage(mapa.getHighlight(provincia, COLOR_SELECCION));
        }
        filasProvincia.values().forEach(fila -> fila.getStyleClass().remove("fila-seleccionada"));
        HBox fila = filasProvincia.get(provincia);
        if (fila != null) {
            fila.getStyleClass().add("fila-seleccionada");
        }
    }

    private void cargarDatos(int countryId) {
        countryQueries countryQueries = new countryQueries(DatabaseConnection.getInstance().getConnection());

        CountryDetails details = countryQueries.getCountryDetails(countryId);
        java.util.List<Province> listaProvincias = countryQueries.getProvincesByCountry(countryId);

        if (details != null) {
            lblCapital.setText(details.capitalName());
            lblGobierno.setText(I18n.catalog(details.government()));
            lblPoblacion.setText(String.valueOf(details.totalPopulation()));
            lblIngresos.setText(String.valueOf(details.totalIngresos()));

            String gov = details.government().toLowerCase();
            if (gov.contains("república") || gov.contains("republic")) {
                icon2.setImage(loadImages.getIcon("republic"));
            } else if (gov.contains("monarquía") || gov.contains("monarchy")) {
                icon2.setImage(loadImages.getIcon("monarchy"));
            } else if (gov.contains("teocrácia") || gov.contains("theocracy")) {
                icon2.setImage(loadImages.getIcon("teocracy"));
            } else {
                icon2.setImage(loadImages.getIcon("dictatorship"));
            }
        }

        Image flagImage = loadFlag(countryId);
        if (flagImage != null) {
            bandera.setImage(flagImage);
        }

        provincias.getChildren().clear();
        filasProvincia.clear();
        for (Province p : listaProvincias) {
            HBox row = new HBox(5);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            row.getStyleClass().add("fila-accion");
            ImageView icon = new ImageView();
            icon.setFitWidth(20);
            icon.setFitHeight(20);
            if (flagImage != null) {
                icon.setImage(flagImage);
            }
            Label nameLabel = new Label(p.name());
            if (p.isCapital()) {
                nameLabel.setText(nameLabel.getText() + I18n.text("province.capital"));
            }
            row.getChildren().addAll(icon, nameLabel);
            row.setOnMouseClicked(e -> {
                seleccionarProvincia(p.name());
                openProvinceView(p.name(), currentCountryId, currentCountryName);
            });
            row.setOnMouseEntered(e -> mostrarHover(p.name(), false));
            row.setOnMouseExited(e -> mostrarHover(null, false));
            filasProvincia.put(p.name(), row);
            provincias.getChildren().add(row);
        }
    }

    private Image loadFlag(int countryId) {
        var f = loadFlags.getFlags(countryId);
        if (f != null) {
            return new Image(f.path(), 120, 60, true, true);
        }
        return null;
    }

    private void openProvinceView(String provinceName, int countryId, String countryName) {
        try {
            provinceQueries pQueries = new provinceQueries(DatabaseConnection.getInstance().getConnection());
            ProvinceData data = pQueries.getProvinceData(provinceName, countryId);
            if (data == null) return;

            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/countryViews/provinceView.fxml"));
            Parent root = loader.load();
            ProvinceViewControllers controller = loader.getController();
            controller.setProvinceData(data, countryName);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(provincias.getScene().getWindow());
            stage.setTitle(provinceName);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openCountryDiplomacia() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/diplomacyViews/countryDiplomacyView.fxml"));
            Parent root = loader.load();
            RelacionesController controller = loader.getController();
            controller.setCountryId(currentCountryId);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(provincias.getScene().getWindow());
            stage.setTitle(I18n.format("diplomacy.title", currentCountryName));
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {
        icon1.setImage(loadImages.getIcon("capital"));
        icon3.setImage(loadImages.getIcon("population"));
        icon4.setImage(loadImages.getIcon("money"));
        icon5.setImage(loadImages.getIcon("diplomacy"));
        botonAtras.setOnAction(e -> goBack());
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
