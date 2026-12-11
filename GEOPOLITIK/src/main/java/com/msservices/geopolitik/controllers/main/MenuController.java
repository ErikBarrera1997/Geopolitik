package com.msservices.geopolitik.controllers.main;

import com.msservices.geopolitik.i18n.I18n;
import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.countryQueries;
import com.msservices.geopolitik.connection.queries.countryQueries.Country;
import com.msservices.geopolitik.connection.queries.countryQueries.CountryResources;
import com.msservices.geopolitik.connection.queries.provinceQueries.Province;
import com.msservices.geopolitik.controllers.country.CountryViewControllers;
import com.msservices.geopolitik.controllers.population.PopulationController;
import com.msservices.geopolitik.controllers.mainMenuBar.WarMinisterController;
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
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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
    private RadioMenuItem languageSpanishItem;

    @FXML
    private RadioMenuItem languageEnglishItem;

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
        ToggleGroup languageGroup = new ToggleGroup();
        languageSpanishItem.setToggleGroup(languageGroup);
        languageEnglishItem.setToggleGroup(languageGroup);
        languageSpanishItem.setSelected(I18n.locale().getLanguage().equals("es"));
        languageEnglishItem.setSelected(I18n.locale().getLanguage().equals("en"));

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
            lblEstadoGobierno.setText(I18n.format("statusbar.government", I18n.catalog(pais.government())));
            lblEstadoGobierno.setGraphic(iconoEstado(iconoGobierno(pais.government())));
        }
        lblEstadoTesoreria.setGraphic(iconoEstado("gold"));
        lblEstadoIngresos.setGraphic(iconoEstado("money"));
        lblEstadoPoblacion.setGraphic(iconoEstado("population"));
        lblEstadoEstabilidad.setGraphic(iconoEstado("star"));
        lblEstadoProvincias.setGraphic(iconoEstado("provinces"));

        double tesoreria = countryQueries.getCountryMoney(11);
        lblEstadoTesoreria.setText(I18n.format("statusbar.treasury", I18n.formatNumber(tesoreria, 0)));
        lblEstadoTesoreria.setTooltip(new Tooltip(I18n.text("statusbar.treasury.tooltip")));

        CountryResources recursos = countryQueries.getCountryResources(11);
        int ingresos = recursos != null ? recursos.ingresos() : 0;
        lblEstadoIngresos.setText(I18n.format("statusbar.income", I18n.formatNumber(ingresos, 0)));
        lblEstadoIngresos.setTooltip(new Tooltip(I18n.text("statusbar.income.tooltip")));

        // Population is summed per province: getCountryResources joins ProvinceResources
        // and repeats each province once per resource, which inflates its population total.
        List<Province> provincias = countryQueries.getProvincesByCountry(11);
        long poblacion = provincias.stream().mapToLong(Province::population).sum();
        lblEstadoPoblacion.setText(I18n.format("statusbar.population", I18n.formatNumber(poblacion, 0)));

        double estabilidad = provincias.stream().mapToInt(Province::morale).average().orElse(0);
        lblEstadoEstabilidad.setText(I18n.format("statusbar.stability", I18n.formatNumber(estabilidad, 0)));
        lblEstadoEstabilidad.setTooltip(new Tooltip(I18n.text("statusbar.stability.tooltip")));
        lblEstadoEstabilidad.getStyleClass().removeAll(ESTABILIDAD_CLASES);
        lblEstadoEstabilidad.getStyleClass().add(estabilidad >= ESTABILIDAD_ALTA ? "estabilidad-alta"
                : estabilidad >= ESTABILIDAD_MEDIA ? "estabilidad-media" : "estabilidad-baja");

        lblEstadoProvincias.setText(I18n.format("statusbar.provinces", provincias.size()));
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

        lblPoblacion.setText(I18n.format("menu.population", I18n.formatNumber(recursos.population(), 0)));
        lblFinanzas.setText(I18n.format("menu.finances", I18n.formatNumber(recursos.ingresos(), 0)));
        lblArea.setText(I18n.format("menu.area", I18n.formatNumber(recursos.area(), 1)));
        lblGasNatural.setText(I18n.format("menu.resource.gas", I18n.formatNumber(recursos.gasNatural(), 0)));
        lblPetroleo.setText(I18n.format("menu.resource.oil", I18n.formatNumber(recursos.petroleo(), 0)));
        lblMadera.setText(I18n.format("menu.resource.wood", I18n.formatNumber(recursos.madera(), 0)));
        lblPesca.setText(I18n.format("menu.resource.fish", I18n.formatNumber(recursos.pesca(), 0)));
        lblUranio.setText(I18n.format("menu.resource.uranium", I18n.formatNumber(recursos.uranio(), 0)));
        lblOro.setText(I18n.format("menu.resource.gold", I18n.formatNumber(recursos.oro(), 0)));
        lblAgricultura.setText(I18n.format("menu.resource.agriculture", I18n.formatNumber(recursos.agricultura(), 0)));
        lblAcero.setText(I18n.format("menu.resource.steel", I18n.formatNumber(recursos.acero(), 0)));
        lblIndustria.setText(I18n.format("menu.resource.industry", I18n.formatNumber(recursos.industria(), 0)));
        lblElectricidad.setText(I18n.format("menu.resource.electricity", I18n.formatNumber(recursos.electricidad(), 0)));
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
    private void selectSpanish() {
        changeLanguage("es");
    }

    @FXML
    private void selectEnglish() {
        changeLanguage("en");
    }

    private void changeLanguage(String languageCode) {
        I18n.setLanguage(languageCode);
        try {
            Stage stage = (Stage) imagenPrincipal.getScene().getWindow();
            FXMLLoader loader = I18n.loader(
                    getClass().getResource("/com/msservices/geopolitik/views/mainView.fxml"));
            Parent root = loader.load();
            stage.getScene().setRoot(root);
            stage.setTitle(I18n.text("app.title"));
        } catch (Exception e) {
            e.printStackTrace();
        }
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
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/populationView.fxml"));
            Parent root = loader.load();
            PopulationController controller = loader.getController();
            controller.setPopulationData(countryPop.countryName(), countryPop.totalPopulation(), 11);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(I18n.format("population.title", countryPop.countryName()));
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
        alert.setTitle(I18n.text("finance.title"));
        alert.setHeaderText(I18n.text("finance.summary"));
        alert.setContentText(String.join("\n",
                I18n.format("menu.finance.line", I18n.text("finance.income"), I18n.formatNumber(recursos.ingresos(), 0)),
                I18n.format("menu.finance.line", I18n.text("finance.oil"), I18n.formatNumber(recursos.petroleo(), 0)),
                I18n.format("menu.finance.line", I18n.text("finance.naturalGas"), I18n.formatNumber(recursos.gasNatural(), 0)),
                I18n.format("menu.finance.line", I18n.text("finance.gold"), I18n.formatNumber(recursos.oro(), 0)),
                I18n.format("menu.finance.line", I18n.text("finance.steel"), I18n.formatNumber(recursos.acero(), 0))));
        alert.initOwner(imagenPrincipal.getScene().getWindow());
        alert.showAndWait();
    }

    private void openWeaponsMarket() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/weaponsViews/weaponsMarketView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(I18n.text("ui.mercado.de.armas"));
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openWarMinister() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/warMinisterView.fxml"));
            Parent root = loader.load();
            WarMinisterController controller = loader.getController();
            controller.setCountryId(11);
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(I18n.text("ui.ministro.de.guerra"));
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openNews() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/newsView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(I18n.text("ui.noticias"));
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openLaboratory() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/laboratoryView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(I18n.text("ui.investigacion"));
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openUnitedNations() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/unitedNationsViews/unitedNationsMainView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(I18n.text("ui.naciones.unidas"));
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openDiplomacia() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/diplomacyViews/diplomacyView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(I18n.text("ui.diplomacia"));
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openProductionView() {
        try {
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/productionViews/productionView.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(imagenPrincipal.getScene().getWindow());
            stage.setTitle(I18n.text("ui.produccion"));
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
    }

    @FXML
    private void onImagenPrincipalClick(MouseEvent event) {
        double colorValue = mapFunctions.getColor((int) event.getX(), (int) event.getY());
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
            FXMLLoader loader = I18n.loader(getClass().getResource("/com/msservices/geopolitik/views/countryViews/countryView.fxml"));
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
}
