package com.msservices.geopolitik.controllers.main;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.countryQueries;
import com.msservices.geopolitik.connection.queries.countryQueries.Country;
import com.msservices.geopolitik.connection.queries.countryQueries.CountryResources;
import com.msservices.geopolitik.connection.queries.provinceQueries.Province;
import com.msservices.geopolitik.controllers.country.CountryViewControllers;
import com.msservices.geopolitik.controllers.population.PopulationController;
import com.msservices.geopolitik.controllers.mainMenuBar.WarMinisterController;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.functions.mapFunctions;
import com.msservices.geopolitik.init.loadFlags;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.init.loadMap;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.effect.Glow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MenuController {

    @FXML
    private ImageView imagenPrincipal;

    @FXML
    private ImageView contornoPais;

    @FXML
    private ScrollPane scrollMapa;

    @FXML
    private Circle etiquetaRoja;

    @FXML
    private Rectangle etiquetaAzul;

    @FXML
    private VBox listaSuperior;

    @FXML
    private VBox listaInferior;

    @FXML
    private ImageView iconArmamento;

    @FXML
    private ImageView iconAccionesMilitares;

    @FXML
    private ImageView iconNoticias;

    @FXML
    private ImageView iconProvincias;

    @FXML
    private ImageView iconInvestigacion;

    @FXML
    private ImageView iconDiplomacia;

    @FXML
    private ImageView iconMundo;

    @FXML
    private ImageView iconPoblacion;

    @FXML
    private ImageView iconFinanzas;

    @FXML
    private ImageView iconGasNatural;

    @FXML
    private ImageView iconPetroleo;

    @FXML
    private ImageView iconMadera;

    @FXML
    private ImageView iconPesca;

    @FXML
    private ImageView iconUranio;

    @FXML
    private ImageView iconOro;

    @FXML
    private ImageView iconAgricultura;

    @FXML
    private ImageView iconAcero;

    @FXML
    private ImageView iconIndustria;

    @FXML
    private ImageView iconElectricidad;

    private int selectedInferiorIndex = -1;
    private loadMap.CountryOutline hoveredCountryOutline;

    @FXML
    private Button botonEjecutar;

    @FXML
    private Label lblPoblacion;

    @FXML
    private Label lblFinanzas;

    @FXML
    private Label lblArea;

    @FXML
    private Label lblGasNatural;

    @FXML
    private Label lblPetroleo;

    @FXML
    private Label lblMadera;

    @FXML
    private Label lblPesca;

    @FXML
    private Label lblUranio;

    @FXML
    private Label lblOro;

    @FXML
    private Label lblAgricultura;

    @FXML
    private Label lblAcero;

    @FXML
    private Label lblIndustria;

    @FXML
    private Label lblElectricidad;

    @FXML
    private Menu menuMinistroGuerra;

    @FXML
    private HBox barraEstado;

    @FXML
    private ImageView banderaEstado;

    @FXML
    private Label lblEstadoPais;

    @FXML
    private Label lblEstadoGobierno;

    @FXML
    private Label lblEstadoTesoreria;

    @FXML
    private Label lblEstadoIngresos;

    @FXML
    private Label lblEstadoPoblacion;

    @FXML
    private Label lblEstadoEstabilidad;

    @FXML
    private Label lblEstadoProvincias;

    private static final int ESTABILIDAD_ALTA = 70;
    private static final int ESTABILIDAD_MEDIA = 40;
    private static final int ICONO_ESTADO = 18;
    private static final List<String> ESTABILIDAD_CLASES = List.of("estabilidad-alta", "estabilidad-media", "estabilidad-baja");

    @FXML
    public void initialize() {
        loadMap.loadMapFromMatch(imagenPrincipal);

        cargarDatosPais();
        cargarIconos();

        Platform.runLater(() -> ajustarMapaAlContenedor());

        scrollMapa.viewportBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
            if (newBounds != null && newBounds.getWidth() > 0 && newBounds.getHeight() > 0) {
                ajustarMapaAlContenedor();
            }
        });

        actualizarBarraEstado();
    }

    /**
     * Refreshes the bottom status bar from the database. Public so that future
     * flows (turns, purchases) can call it after changing the player's state.
     */
    public void actualizarBarraEstado() {
        countryQueries countryQueries = new countryQueries(DatabaseConnection.getInstance().getConnection());

        var bandera = loadFlags.getFlags(11);
        banderaEstado.setImage(bandera != null ? new Image(bandera.path(), 30, 20, false, true) : null);

        Country pais = countryQueries.getCountryById(11);
        if (pais != null) {
            lblEstadoPais.setText(pais.name());
            lblEstadoGobierno.setText("Gobierno: " + pais.government());
            lblEstadoGobierno.setGraphic(iconoEstado(iconoGobierno(pais.government())));
        }
        lblEstadoTesoreria.setGraphic(iconoEstado("gold"));
        lblEstadoIngresos.setGraphic(iconoEstado("money"));
        lblEstadoPoblacion.setGraphic(iconoEstado("population"));
        lblEstadoEstabilidad.setGraphic(iconoEstado("star"));
        lblEstadoProvincias.setGraphic(iconoEstado("provinces"));

        double tesoreria = countryQueries.getCountryMoney(11);
        lblEstadoTesoreria.setText("Tesorería: $" + formatFunctions.formatNumber(tesoreria, 0));
        lblEstadoTesoreria.setTooltip(new Tooltip(
                "Dinero acumulado del que dispone el país para gastar, por ejemplo en el mercado de armas."));

        CountryResources recursos = countryQueries.getCountryResources(11);
        int ingresos = recursos != null ? recursos.ingresos() : 0;
        lblEstadoIngresos.setText("Ingresos: $" + formatFunctions.formatNumber(ingresos, 0));
        lblEstadoIngresos.setTooltip(new Tooltip(
                "Dinero que producen en total todas las provincias del país."));

        // Population is summed per province: getCountryResources joins ProvinceResources
        // and repeats each province once per resource, which inflates its population total.
        List<Province> provincias = countryQueries.getProvincesByCountry(11);
        long poblacion = provincias.stream().mapToLong(Province::population).sum();
        lblEstadoPoblacion.setText("Población: " + formatFunctions.formatNumber(poblacion, 0));

        double estabilidad = provincias.stream().mapToInt(Province::morale).average().orElse(0);
        lblEstadoEstabilidad.setText("Estabilidad: " + formatFunctions.formatNumber(estabilidad, 0) + " %");
        lblEstadoEstabilidad.setTooltip(new Tooltip(
                "Moral media de las provincias del país. Alta: 70 % o más; media: 40 % o más; baja: menos de 40 %."));
        lblEstadoEstabilidad.getStyleClass().removeAll(ESTABILIDAD_CLASES);
        lblEstadoEstabilidad.getStyleClass().add(estabilidad >= ESTABILIDAD_ALTA ? "estabilidad-alta"
                : estabilidad >= ESTABILIDAD_MEDIA ? "estabilidad-media" : "estabilidad-baja");

        lblEstadoProvincias.setText("Provincias: " + provincias.size());
    }

    private ImageView iconoEstado(String nombre) {
        ImageView icono = new ImageView(loadImages.getIcon(nombre));
        icono.setFitWidth(ICONO_ESTADO);
        icono.setFitHeight(ICONO_ESTADO);
        icono.setPreserveRatio(true);
        return icono;
    }

    // Compares the raw Spanish value from the database, as CountryViewControllers does.
    private String iconoGobierno(String gobierno) {
        String valor = gobierno == null ? "" : gobierno.toLowerCase();
        if (valor.contains("república")) return "republic";
        if (valor.contains("monarquía")) return "monarchy";
        if (valor.contains("teocr")) return "teocracy";
        return "dictatorship";
    }

    private void cargarDatosPais() {
        countryQueries countryQueries = new countryQueries(DatabaseConnection.getInstance().getConnection());
        CountryResources recursos = countryQueries.getCountryResources(11);
        if (recursos == null) return;

        lblPoblacion.setText("Población: " + formatFunctions.formatNumber(recursos.population(), 0));
        lblFinanzas.setText("Finanzas: " + formatFunctions.formatNumber(recursos.ingresos(), 0));
        lblArea.setText("Area: " + formatFunctions.formatNumber(recursos.area(), 1));
        lblGasNatural.setText("Gas natural: " + formatFunctions.formatNumber(recursos.gasNatural(), 0));
        lblPetroleo.setText("Petróleo: " + formatFunctions.formatNumber(recursos.petroleo(), 0));
        lblMadera.setText("Madera: " + formatFunctions.formatNumber(recursos.madera(), 0));
        lblPesca.setText("Pesca: " + formatFunctions.formatNumber(recursos.pesca(), 0));
        lblUranio.setText("Uranio: " + formatFunctions.formatNumber(recursos.uranio(), 0));
        lblOro.setText("Oro: " + formatFunctions.formatNumber(recursos.oro(), 0));
        lblAgricultura.setText("Agricultura: " + formatFunctions.formatNumber(recursos.agricultura(), 0));
        lblAcero.setText("Acero: " + formatFunctions.formatNumber(recursos.acero(), 0));
        lblIndustria.setText("Industria: " + formatFunctions.formatNumber(recursos.industria(), 0));
        lblElectricidad.setText("Electricidad: " + formatFunctions.formatNumber(recursos.electricidad(), 0));
    }

    private void cargarIconos() {
        iconArmamento.setImage(loadImages.getIcon("weapons"));
        iconAccionesMilitares.setImage(loadImages.getIcon("military_actions"));
        iconNoticias.setImage(loadImages.getIcon("news"));
        iconProvincias.setImage(loadImages.getIcon("provinces"));
        iconInvestigacion.setImage(loadImages.getIcon("research"));
        iconDiplomacia.setImage(loadImages.getIcon("diplomacy"));
        iconMundo.setImage(loadImages.getIcon("world"));

        iconPoblacion.setImage(loadImages.getIcon("population"));
        iconFinanzas.setImage(loadImages.getIcon("money"));
        iconGasNatural.setImage(loadImages.getIcon("gas"));
        iconPetroleo.setImage(loadImages.getIcon("oil"));
        iconMadera.setImage(loadImages.getIcon("wood"));
        iconPesca.setImage(loadImages.getIcon("fishing"));
        iconUranio.setImage(loadImages.getIcon("uranium"));
        iconOro.setImage(loadImages.getIcon("gold"));
        iconAgricultura.setImage(loadImages.getIcon("farming"));
        iconAcero.setImage(loadImages.getIcon("steel"));
        iconIndustria.setImage(loadImages.getIcon("industry"));
        iconElectricidad.setImage(loadImages.getIcon("electricity"));
    }

    @FXML
    private void onInferiorItemClick(MouseEvent event) {
        Node source = (Node) event.getSource();
        while (source != null && !(source instanceof HBox)) {
            source = source.getParent();
        }
        if (source == null) return;

        HBox row = (HBox) source;
        int index = listaInferior.getChildren().indexOf(row);
        if (index < 0) return;

        for (Node child : listaInferior.getChildren()) {
            child.getStyleClass().remove("list-item-selected");
        }

        row.getStyleClass().add("list-item-selected");
        selectedInferiorIndex = index;

        if (index == 0) {
            openWeaponsMarket();
        } else if (index == 1) {
            openProductionView();
        } else if (index == 2) {
            openNews();
        } else if (index == 4) {
            openLaboratory();
        } else if (index == 5) {
            openDiplomacia();
        }
    }

    @FXML
    private void onPoblacionClick() {
        countryQueries countryQueries = new countryQueries(DatabaseConnection.getInstance().getConnection());
        var countryPop = countryQueries.getTotalCountryPopulation(11);
        if (countryPop == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/populationView.fxml"));
            Parent root = loader.load();
            PopulationController controller = loader.getController();
            controller.setPopulationData(countryPop.countryName(), countryPop.totalPopulation(), 11);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Población - " + countryPop.countryName());
            stage.setResizable(false);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onFinanzasClick() {
        countryQueries countryQueries = new countryQueries(DatabaseConnection.getInstance().getConnection());
        CountryResources recursos = countryQueries.getCountryResources(11);
        if (recursos == null) return;

        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Finanzas");
        alert.setHeaderText("Resumen financiero");
        alert.setContentText(String.join("\n",
                "Ingresos: " + formatFunctions.formatNumber(recursos.ingresos(), 0),
                "Petróleo: " + formatFunctions.formatNumber(recursos.petroleo(), 0),
                "Gas natural: " + formatFunctions.formatNumber(recursos.gasNatural(), 0),
                "Oro: " + formatFunctions.formatNumber(recursos.oro(), 0),
                "Acero: " + formatFunctions.formatNumber(recursos.acero(), 0)));
        alert.initOwner(imagenPrincipal.getScene().getWindow());
        alert.showAndWait();
    }

    private void openWeaponsMarket() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/weaponsViews/weaponsMarketView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Mercado de armas");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openWarMinister() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/warMinister/warMinisterView.fxml"));
            Parent root = loader.load();
            WarMinisterController controller = loader.getController();
            controller.setCountryId(11);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Ministro de guerra");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openHeadquarters() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/warMinister/headquarters.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Cuartel General");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openMilitaryReports() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/warMinister/militaryReports.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Reportes militares");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openNews() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/newsView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Noticias");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openLaboratory() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/laboratoryView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Investigación");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openUnitedNations() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/unitedNationsViews/unitedNationsMainView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Naciones Unidas");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openDiplomacia() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/diplomacyViews/diplomacyView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Diplomacia");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openProductionView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/productionViews/productionView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle("Producción");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public int getSelectedInferiorIndex() {
        return selectedInferiorIndex;
    }

    private void ajustarMapaAlContenedor() {
        if (imagenPrincipal.getImage() == null) return;
        Bounds viewportBounds = scrollMapa.getViewportBounds();
        if (viewportBounds == null) return;

        double viewportWidth = viewportBounds.getWidth();
        if (viewportWidth <= 0) return;

        imagenPrincipal.setFitWidth(viewportWidth);
        imagenPrincipal.setFitHeight(0);
        contornoPais.setFitWidth(viewportWidth);
        contornoPais.setFitHeight(0);
    }

    @FXML
    private void onImagenPrincipalHover(MouseEvent event) {
        int[] coordinates = getMapCoordinates(event);
        if (coordinates == null) {
            hoveredCountryOutline = null;
            contornoPais.setImage(null);
            return;
        }

        if (hoveredCountryOutline != null
                && hoveredCountryOutline.contains(coordinates[0], coordinates[1])) {
            return;
        }

        double colorValue = mapFunctions.getColor(coordinates[0], coordinates[1]);
        String countryName = mapFunctions.getCountryFromList(colorValue);
        if (countryName.equals("Desconocido")) {
            hoveredCountryOutline = null;
            contornoPais.setImage(null);
            return;
        }

        hoveredCountryOutline = loadMap.createCountryOutline(coordinates[0], coordinates[1]);
        contornoPais.setImage(hoveredCountryOutline == null ? null : hoveredCountryOutline.getImage());
    }

    @FXML
    private void onImagenPrincipalExit() {
        hoveredCountryOutline = null;
        contornoPais.setImage(null);
    }

    @FXML
    private void onImagenPrincipalClick(MouseEvent event) {
        int[] coordinates = getMapCoordinates(event);
        if (coordinates == null) return;

        double colorValue = mapFunctions.getColor(coordinates[0], coordinates[1]);
        String countryName = mapFunctions.getCountryFromList(colorValue);
        if (countryName.equals("Desconocido"))
            return;

        countryQueries countryQueries = new countryQueries(DatabaseConnection.getInstance().getConnection());
        Country country = countryQueries.getCountryByName(countryName);
        if (country == null) return;

        openCountryView(country);
    }

    private void openCountryView(Country country) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/countryViews/countryView.fxml"));
            Parent root = loader.load();
            CountryViewControllers controller = loader.getController();
            controller.setCountryData(country.name(), country.idCountry());
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(country.name());
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int[] getMapCoordinates(MouseEvent event) {
        if (imagenPrincipal.getImage() == null || loadMap.getMapWidth() <= 0 || loadMap.getMapHeight() <= 0) {
            return null;
        }

        Bounds imageBounds = imagenPrincipal.getBoundsInLocal();
        if (imageBounds.getWidth() <= 0 || imageBounds.getHeight() <= 0
                || event.getX() < 0 || event.getY() < 0
                || event.getX() >= imageBounds.getWidth() || event.getY() >= imageBounds.getHeight()) {
            return null;
        }

        int x = (int) (event.getX() * loadMap.getMapWidth() / imageBounds.getWidth());
        int y = (int) (event.getY() * loadMap.getMapHeight() / imageBounds.getHeight());
        return new int[]{x, y};
    }
}
