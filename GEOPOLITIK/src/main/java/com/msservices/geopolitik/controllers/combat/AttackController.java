package com.msservices.geopolitik.controllers.combat;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.attackQueries;
import com.msservices.geopolitik.connection.queries.attackQueries.ProvinceObjective;
import com.msservices.geopolitik.connection.queries.attackQueries.ProvinceWeapon;
import com.msservices.geopolitik.functions.combatFuctions.combatResults;
import com.msservices.geopolitik.functions.combatFuctions.missileActions;
import com.msservices.geopolitik.functions.combatFuctions.operationData;
import com.msservices.geopolitik.functions.combatFuctions.operationData.InfraestructuraFijada;
import com.msservices.geopolitik.functions.combatFuctions.options;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.functions.provinceMapFunctions.provinceMap;
import com.msservices.geopolitik.functions.provinceMapFunctions.provinceMapFunctions;
import com.msservices.geopolitik.init.entity.combatAction;
import com.msservices.geopolitik.init.entity.combatOption;
import com.msservices.geopolitik.init.loadCombatActions;
import com.msservices.geopolitik.init.loadFlags;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.attack;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

public class AttackController implements interaction, attack {

    @FXML private VBox listaAcciones;
    @FXML private Button botonAtras;
    @FXML private ImageView lblCountryOrigin;
    @FXML private ImageView lblCountryDestiny;
    @FXML private Label descripcion;
    @FXML private VBox listaOpciones;
    @FXML private VBox listaObjetivosFijados;
    @FXML private Rectangle botonEliminar;
    @FXML private Button botonAtaque;
    @FXML private Button botonCancelar;

    // Infrastructure selection inner window (combatObjetivesView.fxml)
    @FXML private VBox listaObjetivos;
    @FXML private ScrollPane scrollObjetivos;
    @FXML private Label tituloObjetivos;
    @FXML private Label lblMensajeObjetivos;
    @FXML private Button botonAceptarObjetivos;

    @FXML private Pane mapaProvincias;
    @FXML private ImageView imagenProvincias;
    @FXML private ImageView resaltadoSeleccion;
    @FXML private ImageView resaltadoHover;
    @FXML private Label lblProvinciaMapa;

    @FXML private VBox listaProvinciasPropias;
    @FXML private Label lblArmaAccion;
    @FXML private Label totalArmas;
    @FXML private Label toAttack;

    private static final int ORIGIN_COUNTRY_ID = 11;

    // Objectives list (not attack types): displayed objective, icon and internal selector.
    private static final String[][] OBJECTIVES = {
        {"Atacar infraestructura civil", "civillian_inf_objectives", "CIVIL_INFRA"},
        {"Atacar infraestructura militar", "military_inf_objectives", "MILITARY_INFRA"},
        {"Atacar civiles", "civillian_objectives", "CIVILIANS"},
        {"Atacar objetivos militares", "military_objectives", "MILITARY_OBJECTIVES"}
    };

    private static final String SIN_INFORMACION = "sin información disponible";
    private static final double MAP_FIT_HEIGHT = 260.0;
    private static final double MAP_SIN_DATOS_WIDTH = 340.0;
    private static final double MAP_SIN_DATOS_HEIGHT = 220.0;

    private static final int COLOR_HOVER = 0x66FFFFFF;
    private static final int COLOR_SELECCION = 0xE6E0B040;
    private static final double MARGEN_ETIQUETA = 14;

    private final Set<String> objetivosAgregados = new LinkedHashSet<>();
    private final Map<Integer, Integer> aportesPorProvincia = new LinkedHashMap<>();
    private final Map<Integer, HBox> filasProvinciaPropia = new HashMap<>();
    private final Set<String> provinciasEnBase = new HashSet<>();

    // Fixed infrastructures per objective type (CIVIL_INFRA / MILITARY_INFRA), keyed by provinceId:infraId.
    private final Map<String, Map<String, InfraestructuraFijada>> infraFijadasPorObjetivo = new LinkedHashMap<>();

    // State of the inner windows (populated via setters before showAndWait)
    private String mensajeModal;
    private boolean modalSoloLectura;
    private Consumer<Map<Integer, Integer>> onAceptarObjetivos;
    private final Map<Integer, Label> cantidadPorInfraEnModal = new HashMap<>();

    // Whether enemy provinces have been spied on. Currently false by default.
    private boolean isSpied = false;

    private combatAction action;
    // combatFunctions class indicated by the action selected in the list.
    private Class<?> actionClass;
    private int countryId;
    private String countryName;
    private String selectedObjective = "CIVIL_INFRA";

    private provinceMap mapa;
    private String provinciaHover;
    private String provinciaSeleccionada;

    private int toAttackQuantity;
    private Label etiquetaSinMapa;

    @FXML
    public void initialize() {
        if (botonAtras != null) {
            botonAtras.setOnAction(e -> goBack());
        }
        if (listaAcciones != null) {
            loadCombatActions();
        }
        if (botonCancelar != null) {
            botonCancelar.setOnAction(e -> goBack());
        }
        if (botonAceptarObjetivos != null) {
            botonAceptarObjetivos.setOnAction(e -> confirmarSeleccionObjetivos());
        }
        if (botonAtaque != null) {
            botonAtaque.setOnAction(e -> launchAttack());
            botonAtaque.setDisable(toAttackQuantity <= 0);
        }
        if (listaOpciones != null) {
            loadObjectives();
        }
    }

    public void setCombatOption(combatOption option) {
        if (option != null) {
            setCombatAction(combatAction.fromOption(option));
        }
    }

    public void setCombatAction(combatAction action) {
        this.action = action;
        this.actionClass = action != null ? action.getActionClass() : null;
        if (action == null) {
            return;
        }
        if (descripcion != null) {
            descripcion.setText(action.getDescription());
        }
        if (lblArmaAccion != null) {
            actualizarArmaYLstPropias();
        }
    }

    public void setCountryData(int countryId, String countryName) {
        this.countryId = countryId;
        this.countryName = countryName;
        provinciasEnBase.clear();
        if (countryId > 0) {
            provinciasEnBase.addAll(new attackQueries(DatabaseConnection.getInstance().getConnection())
                    .getProvinceNamesByCountry(countryId));
        }
        loadFlags();
        if (mapaProvincias != null) {
            cargarMapaProvincias(countryId);
        }
        if (listaProvinciasPropias != null) {
            actualizarArmaYLstPropias();
        }
    }

    private void loadFlags() {
        if (lblCountryOrigin != null) {
            var originFlag = loadFlags.getFlags(ORIGIN_COUNTRY_ID);
            if (originFlag != null) {
                lblCountryOrigin.setImage(new Image(originFlag.path(), 80, 40, true, true));
            }
        }
        if (lblCountryDestiny != null && countryId > 0) {
            var destinyFlag = loadFlags.getFlags(countryId);
            if (destinyFlag != null) {
                lblCountryDestiny.setImage(new Image(destinyFlag.path(), 80, 40, true, true));
            }
        }
    }

    // ---- Province map (reused from the countryView -> provinceView flow) ----

    private void cargarMapaProvincias(int countryId) {
        if (etiquetaSinMapa != null) {
            mapaProvincias.getChildren().remove(etiquetaSinMapa);
            etiquetaSinMapa = null;
        }
        mapa = provinceMapFunctions.getMap(countryId);
        provinciaSeleccionada = null;
        provinciaHover = null;
        resaltadoHover.setImage(null);
        resaltadoSeleccion.setImage(null);
        lblProvinciaMapa.setVisible(false);

        if (mapa != null && mapa.getImage() != null) {
            imagenProvincias.setImage(mapa.getImage());
            double ratio = mapa.getImage().getWidth() / mapa.getImage().getHeight();
            double fitH = MAP_FIT_HEIGHT;
            double fitW = Math.round(fitH * ratio);
            ajustarContenedorMapa(fitW, fitH);
        } else {
            imagenProvincias.setImage(null);
            ajustarContenedorMapa(MAP_SIN_DATOS_WIDTH, MAP_SIN_DATOS_HEIGHT);
            etiquetaSinMapa = new Label("Mapa de provincias no disponible" + (countryName != null ? " para " + countryName : ""));
            etiquetaSinMapa.getStyleClass().add("etiqueta-sin-mapa");
            etiquetaSinMapa.setWrapText(true);
            etiquetaSinMapa.setMaxWidth(MAP_SIN_DATOS_WIDTH - 16);
            etiquetaSinMapa.setAlignment(Pos.CENTER);
            etiquetaSinMapa.layoutXProperty().bind(mapaProvincias.widthProperty().subtract(etiquetaSinMapa.widthProperty()).divide(2));
            etiquetaSinMapa.layoutYProperty().bind(mapaProvincias.heightProperty().subtract(etiquetaSinMapa.heightProperty()).divide(2));
            mapaProvincias.getChildren().add(etiquetaSinMapa);
        }
    }

    // Resizes the container Pane to match the drawn map size as closely as possible.
    private void ajustarContenedorMapa(double mapW, double mapH) {
        double paneW = mapW + 4;
        double paneH = mapH + 4;
        mapaProvincias.setMinSize(paneW, paneH);
        mapaProvincias.setPrefSize(paneW, paneH);
        mapaProvincias.setMaxSize(paneW, paneH);

        for (ImageView vista : new ImageView[]{imagenProvincias, resaltadoSeleccion, resaltadoHover}) {
            if (vista == null) continue;
            vista.setFitWidth(mapW);
            vista.setFitHeight(mapH);
        }
    }

    @FXML
    private void onMapaProvinciasMoved(MouseEvent event) {
        String provincia = provinciaEn(event);
        imagenProvincias.setCursor(provincia != null ? Cursor.HAND : Cursor.DEFAULT);
        mostrarHover(provincia, true);
        if (provincia != null && mapaProvincias != null) {
            Point2D enPanel = mapaProvincias.sceneToLocal(imagenProvincias.localToScene(event.getX(), event.getY()));
            moverEtiqueta(enPanel.getX(), enPanel.getY());
        }
    }

    @FXML
    private void onMapaProvinciasExited() {
        mostrarHover(null, false);
    }

    @FXML
    private void onMapaProvinciasClick(MouseEvent event) {
        String provincia = provinciaEn(event);
        if (provincia == null) {
            return;
        }
        seleccionarProvinciaEnMapa(provincia);
        // For infrastructures, the target is only fixed after choosing quantities in the inner window.
        if (!esObjetivoInfraestructura(selectedObjective)) {
            agregarObjetivoFijado(provincia);
        }
    }

    private String provinciaEn(MouseEvent event) {
        if (mapa == null || imagenProvincias == null) {
            return null;
        }
        Bounds bounds = imagenProvincias.getLayoutBounds();
        return mapa.getProvince(event.getX(), event.getY(), bounds.getWidth(), bounds.getHeight());
    }

    private void mostrarHover(String provincia, boolean conEtiqueta) {
        if (!Objects.equals(provincia, provinciaHover)) {
            provinciaHover = provincia;
            if (resaltadoHover != null) {
                resaltadoHover.setImage(provincia != null && mapa != null ? mapa.getHighlight(provincia, COLOR_HOVER) : null);
            }
        }
        if (lblProvinciaMapa == null) {
            return;
        }
        if (provincia == null || !conEtiqueta) {
            lblProvinciaMapa.setVisible(false);
            return;
        }
        boolean conDatos = provinciasEnBase.contains(provincia);
        lblProvinciaMapa.setText(conDatos ? provincia : provincia + " (sin datos)");
        lblProvinciaMapa.getStyleClass().remove("sin-datos");
        if (!conDatos) {
            lblProvinciaMapa.getStyleClass().add("sin-datos");
        }
        lblProvinciaMapa.setVisible(true);
    }

    private void moverEtiqueta(double x, double y) {
        if (lblProvinciaMapa == null || mapaProvincias == null) {
            return;
        }
        double ancho = lblProvinciaMapa.prefWidth(-1);
        double alto = lblProvinciaMapa.prefHeight(-1);
        double posX = x + MARGEN_ETIQUETA;
        double posY = y + MARGEN_ETIQUETA;
        if (posX + ancho > mapaProvincias.getWidth()) posX = x - ancho - MARGEN_ETIQUETA / 2;
        if (posY + alto > mapaProvincias.getHeight()) posY = y - alto - MARGEN_ETIQUETA / 2;
        lblProvinciaMapa.resizeRelocate(Math.max(0, posX), Math.max(0, posY), ancho, alto);
    }

    private void seleccionarProvinciaEnMapa(String provincia) {
        provinciaSeleccionada = provincia;
        if (resaltadoSeleccion != null && mapa != null) {
            resaltadoSeleccion.setImage(mapa.getHighlight(provincia, COLOR_SELECCION));
        }
    }

    // ---- Fixed target provinces: available weapons depending on isSpied ----

    public boolean isSpied() {
        return isSpied;
    }

    public void setIsSpied(boolean isSpied) {
        this.isSpied = isSpied;
        refrescarObjetivosFijados();
    }

    private void agregarObjetivoFijado(String nombreProvincia) {
        if (listaObjetivosFijados == null || nombreProvincia == null || nombreProvincia.isBlank()) {
            return;
        }
        if (!objetivosAgregados.add(nombreProvincia)) {
            return;
        }
        listaObjetivosFijados.getChildren().add(buildObjetivoRow(nombreProvincia));
    }

    private void refrescarObjetivosFijados() {
        if (listaObjetivosFijados == null) {
            return;
        }
        listaObjetivosFijados.getChildren().clear();
        for (String nombreProvincia : objetivosAgregados) {
            if (nombreProvincia != null && !nombreProvincia.isBlank()) {
                listaObjetivosFijados.getChildren().add(buildObjetivoRow(nombreProvincia));
            }
        }
        for (Map<String, InfraestructuraFijada> porClave : infraFijadasPorObjetivo.values()) {
            for (InfraestructuraFijada infra : porClave.values()) {
                if (infra.quantity() > 0) {
                    listaObjetivosFijados.getChildren().add(buildInfraFijadaRow(infra));
                }
            }
        }
    }

    private VBox buildInfraFijadaRow(InfraestructuraFijada infra) {
        VBox row = new VBox(3);
        row.getStyleClass().add("fila-seleccion");
        row.setUserData(infra);

        Label provincia = new Label(infra.provinceName());
        provincia.getStyleClass().add("texto-provincia");

        Label detalle = new Label("- " + infra.infraName() + " x" + infra.quantity()
                + " (id " + infra.idInfra() + ")");
        detalle.getStyleClass().add("texto-objetivo");

        row.getChildren().addAll(provincia, detalle);
        return row;
    }

    private VBox buildObjetivoRow(String nombreProvincia) {
        VBox row = new VBox(3);
        row.getStyleClass().add("fila-seleccion");
        row.setUserData(nombreProvincia);

        Label provincia = new Label(nombreProvincia);
        provincia.getStyleClass().add("texto-provincia");
        row.getChildren().add(provincia);

        if (!isSpied) {
            row.getChildren().add(crearLabelSinInformacion());
            return row;
        }

        attackQueries queries = new attackQueries(DatabaseConnection.getInstance().getConnection());
        List<ProvinceWeapon> armas = queries.getWeaponsByProvince(nombreProvincia, countryId);
        if (armas.isEmpty()) {
            row.getChildren().add(crearLabelSinInformacion());
        } else {
            for (ProvinceWeapon arma : armas) {
                Label armaLabel = new Label("- " + arma.weaponName() + " (x" + arma.quantity() + ")");
                armaLabel.getStyleClass().add("texto-objetivo");
                row.getChildren().add(armaLabel);
            }
        }
        return row;
    }

    private Label crearLabelSinInformacion() {
        Label sinInfo = new Label(SIN_INFORMACION);
        sinInfo.getStyleClass().add("texto-objetivo");
        return sinInfo;
    }

    @FXML
    private void borrarObjetivos(javafx.scene.input.MouseEvent e) {
        if (listaObjetivosFijados != null) {
            listaObjetivosFijados.getChildren().clear();
        }
        objetivosAgregados.clear();
        infraFijadasPorObjetivo.clear();
    }

    private void loadObjectives() {
        listaOpciones.getChildren().clear();
        HBox firstRow = null;
        for (String[] objective : OBJECTIVES) {
            String key = objective[2];
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setUserData(key);
            row.getStyleClass().add("fila-accion");

            ImageView icon = new ImageView();
            icon.setFitWidth(24);
            icon.setFitHeight(24);
            Image img = loadImages.getIcon(objective[1]);
            if (img != null) {
                icon.setImage(img);
            }

            Label label = new Label(objective[0]);
            label.getStyleClass().add("texto-dato");

            row.getChildren().addAll(icon, label);
            row.setOnMouseClicked(e -> {
                seleccionarObjetivo(key, row);
                onClickObjetivo(key);
            });
            listaOpciones.getChildren().add(row);
            if (firstRow == null) {
                firstRow = row;
            }
        }

        if (firstRow != null) {
            seleccionarObjetivo(OBJECTIVES[0][2], firstRow);
        }
    }

    private void seleccionarObjetivo(String key, HBox selectedRow) {
        selectedObjective = key;
        if (listaOpciones != null) {
            for (Node child : listaOpciones.getChildren()) {
                child.getStyleClass().remove("fila-seleccionada");
            }
        }
        if (selectedRow != null && !selectedRow.getStyleClass().contains("fila-seleccionada")) {
            selectedRow.getStyleClass().add("fila-seleccionada");
        }
    }

    /** Action performed on a real click on an objectives list row. */
    private void onClickObjetivo(String key) {
        if (!esObjetivoInfraestructura(key)) {
            return;
        }
        if (!puedeDestruirInfraestructura()) {
            mostrarAvisoArmaInfraestructura();
            return;
        }
        abrirVentanaInfraestructuras(key, null);
    }

    /** Message-style warning (same Alert used by launchAttack) for weapons incompatible with infrastructures. */
    private void mostrarAvisoArmaInfraestructura() {
        String arma = lblArmaAccion != null ? lblArmaAccion.getText() : null;
        showAlert(Alert.AlertType.WARNING, "Arma no válida para infraestructuras",
                "Solo misiles y artillería autopropulsada pueden destruir infraestructuras."
                        + (arma != null && !arma.isBlank() ? "\nEsta acción usa: " + arma + "." : ""));
    }

    private boolean esObjetivoInfraestructura(String key) {
        return "CIVIL_INFRA".equals(key) || "MILITARY_INFRA".equals(key);
    }

    /** Only missiles and self-propelled artillery can destroy infrastructures. */
    private boolean puedeDestruirInfraestructura() {
        if (action == null) {
            return false;
        }
        attackQueries queries = new attackQueries(DatabaseConnection.getInstance().getConnection());
        String tipo = queries.getWeaponType(action.getIdWeapon());
        String nombre = queries.getWeaponName(action.getIdWeapon());
        return "misil".equalsIgnoreCase(tipo)
                || (nombre != null && nombre.toLowerCase().contains("artillería propulsada"))
                || action.getActionClass() == missileActions.class;
    }

    private List<InfraestructuraFijada> seleccionInfraFijadaActual() {
        return seleccionInfraFijadaPorTipo(selectedObjective);
    }

    private List<InfraestructuraFijada> seleccionInfraFijadaPorTipo(String key) {
        Map<String, InfraestructuraFijada> porClave = infraFijadasPorObjetivo.getOrDefault(key, Map.of());
        List<InfraestructuraFijada> lista = new ArrayList<>();
        for (InfraestructuraFijada infra : porClave.values()) {
            if (infra.quantity() > 0) {
                lista.add(infra);
            }
        }
        return lista;
    }

    private int totalSeleccionInfra(String key) {
        return seleccionInfraFijadaPorTipo(key).stream().mapToInt(InfraestructuraFijada::quantity).sum();
    }

    private static String claveInfraFijada(int idProvince, int idInfra) {
        return idProvince + ":" + idInfra;
    }

    public record ModalObjetivo(int id, String provincia, String nombre, int disponible, int seleccionada) {
    }

    /** Opens the inner window showing only the selected province's infrastructures of the chosen type. */
    private void abrirVentanaInfraestructuras(String key, String mensajeExtra) {
        if (!puedeDestruirInfraestructura()) {
            mostrarAvisoArmaInfraestructura();
            return;
        }

        boolean civil = "CIVIL_INFRA".equals(key);
        String titulo = civil ? "Infraestructura civil" : "Infraestructura militar";
        String tipoTexto = civil ? "civiles" : "militares";

        if (provinciaSeleccionada == null || provinciaSeleccionada.isBlank()) {
            showAlert(Alert.AlertType.INFORMATION, "Sin provincia seleccionada",
                    "Selecciona una provincia en el mapa para elegir sus infraestructuras "
                            + tipoTexto + ".");
            return;
        }

        List<ProvinceObjective> disponibles = List.of();
        if (countryId > 0) {
            attackQueries queries = new attackQueries(DatabaseConnection.getInstance().getConnection());
            disponibles = (civil
                    ? queries.getCivilInfrastructureByProvince(provinciaSeleccionada, countryId)
                    : queries.getMilitaryInfrastructureByProvince(provinciaSeleccionada, countryId)).stream()
                    .filter(o -> o.idObjective() > 0 && o.objectiveQuantity() > 0)
                    .toList();
        }

        if (disponibles.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "Sin infraestructuras disponibles",
                    "No hay infraestructuras " + tipoTexto + " disponibles en "
                            + provinciaSeleccionada + ".");
            return;
        }

        int idProvince = disponibles.get(0).idProvince();
        String nombreProvincia = disponibles.get(0).provinceName();
        Map<Integer, ProvinceObjective> disponiblesPorId = new LinkedHashMap<>();
        Map<String, InfraestructuraFijada> fijadasActuales = infraFijadasPorObjetivo
                .getOrDefault(key, Map.of());

        String mensaje = mensajeExtra;
        List<ModalObjetivo> filas = new ArrayList<>();
        for (ProvinceObjective objetivo : disponibles) {
            disponiblesPorId.put(objetivo.idObjective(), objetivo);
            InfraestructuraFijada previa = fijadasActuales.get(
                    claveInfraFijada(idProvince, objetivo.idObjective()));
            int previaCantidad = previa != null ? previa.quantity() : 0;
            int elegida = Math.min(Math.max(0, previaCantidad), objetivo.objectiveQuantity());
            filas.add(new ModalObjetivo(objetivo.idObjective(), objetivo.provinceName(),
                    objetivo.objectiveName(), objetivo.objectiveQuantity(), elegida));
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/msservices/geopolitik/views/combatViews/combatObjetivesView.fxml"));
            Parent root = loader.load();
            AttackController modal = loader.getController();
            modal.setModalObjetivos(titulo + " - " + nombreProvincia, mensaje, false, filas, elegidas -> {
                Map<String, InfraestructuraFijada> destino = infraFijadasPorObjetivo
                        .computeIfAbsent(key, k -> new LinkedHashMap<>());
                destino.entrySet().removeIf(en -> en.getValue().idProvince() == idProvince);
                for (Map.Entry<Integer, Integer> en : elegidas.entrySet()) {
                    ProvinceObjective po = disponiblesPorId.get(en.getKey());
                    int cantidad = en.getValue() != null ? en.getValue() : 0;
                    if (po != null && cantidad > 0) {
                        destino.put(claveInfraFijada(idProvince, po.idObjective()),
                                new InfraestructuraFijada(po.idProvince(), po.provinceName(),
                                        po.idObjective(), po.objectiveName(), cantidad, 0));
                    }
                }
                refrescarObjetivosFijados();
            });
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(getWindow());
            stage.setTitle(titulo);
            stage.setScene(new Scene(root));
            stage.sizeToScene();
            stage.setOnShown(e -> {
                modal.ajustarTamanioALista();
                stage.sizeToScene();
            });
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error de ataque",
                    "No se pudo abrir la selección de infraestructuras.");
        }
    }

    private static final double MAX_SCROLL_OBJETIVOS = 280.0;

    private final Map<Integer, Integer> disponiblePorInfraEnModal = new HashMap<>();

    /** Configures the content of combatObjetivesView.fxml before showing it. */
    public void setModalObjetivos(String titulo, String mensaje, boolean soloLectura,
                                  List<ModalObjetivo> filas, Consumer<Map<Integer, Integer>> onAceptar) {
        this.mensajeModal = mensaje;
        this.modalSoloLectura = soloLectura;
        this.onAceptarObjetivos = onAceptar;
        this.cantidadPorInfraEnModal.clear();
        this.disponiblePorInfraEnModal.clear();
        if (tituloObjetivos != null && titulo != null) {
            tituloObjetivos.setText(titulo);
        }
        if (listaObjetivos != null) {
            listaObjetivos.getChildren().clear();
            for (ModalObjetivo fila : filas) {
                disponiblePorInfraEnModal.put(fila.id(), fila.disponible());
                listaObjetivos.getChildren().add(buildFilaModalObjetivo(fila));
            }
        }
        actualizarMensajeModal(mensaje);
        if (botonAceptarObjetivos != null) {
            botonAceptarObjetivos.setDisable(soloLectura || filas.isEmpty());
        }
        ajustarTamanioALista();
    }

    /** Adjusts the height of the list, ScrollPane and container to the actual number of rows. */
    private void ajustarTamanioALista() {
        if (listaObjetivos == null) {
            return;
        }
        listaObjetivos.applyCss();
        double anchoDisponible = listaObjetivos.getWidth() > 20
                ? listaObjetivos.getWidth() - listaObjetivos.getInsets().getLeft()
                        - listaObjetivos.getInsets().getRight()
                : 340.0;

        double altoFilas = 0;
        int count = listaObjetivos.getChildren().size();
        for (Node fila : listaObjetivos.getChildren()) {
            fila.applyCss();
            altoFilas += fila.prefHeight(anchoDisponible);
        }
        double altoContenido = altoFilas
                + listaObjetivos.getSpacing() * Math.max(0, count - 1)
                + listaObjetivos.getInsets().getTop()
                + listaObjetivos.getInsets().getBottom();

        listaObjetivos.setMinHeight(altoContenido);
        listaObjetivos.setPrefHeight(altoContenido);
        listaObjetivos.setMaxHeight(altoContenido);

        if (scrollObjetivos != null) {
            double borde = scrollObjetivos.getInsets().getTop() + scrollObjetivos.getInsets().getBottom() + 4;
            double altoScroll = Math.min(MAX_SCROLL_OBJETIVOS, altoContenido + borde);
            scrollObjetivos.setVisible(count > 0);
            scrollObjetivos.setManaged(count > 0);
            scrollObjetivos.setMinHeight(altoScroll);
            scrollObjetivos.setPrefHeight(altoScroll);
            scrollObjetivos.setMaxHeight(altoScroll);
        }
    }

    private HBox buildFilaModalObjetivo(ModalObjetivo objetivo) {
        HBox fila = new HBox(8);
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.getStyleClass().add("fila-objetivo");
        fila.setUserData(objetivo.id());

        Label texto = new Label(objetivo.nombre() + " (" + objetivo.provincia()
                + ") - Disponibles: " + formatFunctions.formatNumber(objetivo.disponible(), 0));
        texto.setWrapText(true);

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button menos = new Button("-");
        menos.setPrefWidth(30);
        Label cantidad = new Label(String.valueOf(objetivo.seleccionada()));
        cantidad.setMinWidth(28);
        cantidad.setAlignment(Pos.CENTER);
        Button mas = new Button("+");
        mas.setPrefWidth(30);
        menos.setOnAction(e -> cambiarCantidadModal(objetivo.id(), -1));
        mas.setOnAction(e -> cambiarCantidadModal(objetivo.id(), 1));
        cantidadPorInfraEnModal.put(objetivo.id(), cantidad);

        fila.getChildren().addAll(texto, spacer, menos, cantidad, mas);
        return fila;
    }

    private void cambiarCantidadModal(int idInfra, int delta) {
        Label cantidad = cantidadPorInfraEnModal.get(idInfra);
        if (cantidad == null) {
            return;
        }
        int actual = Integer.parseInt(cantidad.getText());
        int maximo = disponiblePorInfraEnModal.getOrDefault(idInfra, 0);
        int nuevo = Math.max(0, Math.min(maximo, actual + delta));
        cantidad.setText(String.valueOf(nuevo));
        if (botonAceptarObjetivos != null) {
            int total = cantidadPorInfraEnModal.values().stream()
                    .mapToInt(l -> Integer.parseInt(l.getText())).sum();
            botonAceptarObjetivos.setDisable(total <= 0);
        }
        actualizarMensajeModal(null);
    }

    private void confirmarSeleccionObjetivos() {
        if (modalSoloLectura) {
            goBack();
            return;
        }
        Map<Integer, Integer> elegidas = new LinkedHashMap<>();
        for (Map.Entry<Integer, Label> entrada : cantidadPorInfraEnModal.entrySet()) {
            int cantidad = Integer.parseInt(entrada.getValue().getText());
            if (cantidad > 0) {
                elegidas.put(entrada.getKey(), cantidad);
            }
        }
        if (elegidas.isEmpty()) {
            actualizarMensajeModal("Selecciona al menos una infraestructura a atacar (pulsa +).");
            return;
        }
        if (onAceptarObjetivos != null) {
            onAceptarObjetivos.accept(elegidas);
        }
        goBack();
    }

    private void actualizarMensajeModal(String mensaje) {
        this.mensajeModal = mensaje;
        if (lblMensajeObjetivos != null) {
            boolean visible = mensaje != null && !mensaje.isBlank();
            lblMensajeObjetivos.setText(visible ? mensaje : "");
            lblMensajeObjetivos.setVisible(visible);
            lblMensajeObjetivos.setManaged(visible);
        }
    }

    // ---- Own provinces and weapon of the military action type ----

    private void actualizarArmaYLstPropias() {
        if (action == null || listaProvinciasPropias == null) {
            return;
        }
        int idWeapon = action.getIdWeapon();
        attackQueries queries = new attackQueries(DatabaseConnection.getInstance().getConnection());

        List<ProvinceWeapon> rows = queries.getProvincesByWeapon(ORIGIN_COUNTRY_ID, idWeapon);
        String weaponName = queries.getWeaponName(idWeapon);
        if (weaponName == null && !rows.isEmpty()) {
            weaponName = rows.get(0).weaponName();
        }
        if (lblArmaAccion != null) {
            lblArmaAccion.setText(weaponName != null ? weaponName : ("Arma #" + idWeapon));
        }

        toAttackQuantity = 0;
        aportesPorProvincia.clear();
        filasProvinciaPropia.clear();
        listaProvinciasPropias.getChildren().clear();

        for (ProvinceWeapon pw : rows) {
            HBox fila = crearFilaProvinciaPropia(pw);
            filasProvinciaPropia.put(pw.idProvince(), fila);
            listaProvinciasPropias.getChildren().add(fila);
        }

        int total = queries.getTotalWeaponByCountry(ORIGIN_COUNTRY_ID, idWeapon);
        if (totalArmas != null) {
            totalArmas.setText(formatFunctions.formatNumber(total, 0));
        }
        actualizarEtiquetaToAttack();
    }

    private HBox crearFilaProvinciaPropia(ProvinceWeapon pw) {
        HBox fila = new HBox(8);
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.getStyleClass().add("fila-accion");
        fila.setUserData(pw);

        Label nombreProvincia = new Label(pw.provinceName());
        nombreProvincia.getStyleClass().add("texto-provincia");

        Pane spacer = new Pane();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label cantidadArma = new Label(pw.weaponName() + ": " + formatFunctions.formatNumber(pw.quantity(), 0));
        cantidadArma.getStyleClass().add("texto-objetivo");

        fila.getChildren().addAll(nombreProvincia, spacer);
        Image iconoArma = getWeaponIcon(pw.weaponName());
        if (iconoArma != null) {
            ImageView iconoView = new ImageView(iconoArma);
            iconoView.setFitWidth(24);
            iconoView.setFitHeight(24);
            iconoView.setPreserveRatio(true);
            fila.getChildren().add(iconoView);
        }
        fila.getChildren().add(cantidadArma);

        if (pw.quantity() > 0) {
            fila.setOnMouseClicked(e -> alternarProvinciaPropia(pw));
        } else {
            fila.getStyleClass().add("fila-sin-arma");
            Tooltip.install(fila, new Tooltip("Sin " + pw.weaponName() + " disponible"));
        }
        return fila;
    }

    private Image getWeaponIcon(String weaponName) {
        if (weaponName == null) return null;
        String normalized = weaponName.toLowerCase();
        Image image = loadImages.getWeaponImage(normalized);
        if (image != null) return image;

        return switch (normalized) {
            case "helicóptero de ataque" -> loadImages.getWeaponImage("helicóptero");
            case "systema antiaéreo" -> loadImages.getWeaponImage("sistema antiaéreo");
            case "sistema antimisiles" -> loadImages.getWeaponImage("sistema antimisil");
            case "misil crucero" -> loadImages.getWeaponImage("misil de crucero");
            default -> null;
        };
    }

    private void alternarProvinciaPropia(ProvinceWeapon pw) {
        // Only sums provinces that have that weapon available.
        if (pw.quantity() <= 0) {
            return;
        }

        HBox fila = filasProvinciaPropia.get(pw.idProvince());
        Integer previo = aportesPorProvincia.remove(pw.idProvince());
        if (previo != null) {
            toAttackQuantity -= previo;
            if (fila != null) {
                fila.getStyleClass().remove("fila-seleccionada");
            }
        } else {
            aportesPorProvincia.put(pw.idProvince(), pw.quantity());
            toAttackQuantity += pw.quantity();
            if (fila != null && !fila.getStyleClass().contains("fila-seleccionada")) {
                fila.getStyleClass().add("fila-seleccionada");
            }
        }

        if (toAttackQuantity < 0) {
            toAttackQuantity = 0;
        }
        actualizarEtiquetaToAttack();
    }

    private void actualizarEtiquetaToAttack() {
        if (toAttack != null) {
            toAttack.setText(formatFunctions.formatNumber(toAttackQuantity, 0));
        }
        if (botonAtaque != null) {
            botonAtaque.setDisable(toAttackQuantity <= 0);
        }
    }

    public int getToAttack() {
        return toAttackQuantity;
    }

    // ---- combatView actions list (with combatAction class assigning id) ----

    private void loadCombatActions() {
        List<combatAction> actions = combatAction.fromOptions(loadCombatActions.getCombatList());
        listaAcciones.getChildren().clear();

        for (combatAction action : actions) {
            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("fila-accion");
            row.setPickOnBounds(true);
            row.setUserData(action);

            ImageView icon = new ImageView();
            icon.setFitWidth(28);
            icon.setFitHeight(28);
            Image attackImage = loadImages.getAttackIcon(String.valueOf(action.getId()));
            if (attackImage != null) {
                icon.setImage(attackImage);
            }

            Label label = new Label(action.getName());
            label.getStyleClass().add("texto-dato");

            row.getChildren().addAll(icon, label);
            row.setOnMouseClicked(e -> openAttackView(action));
            listaAcciones.getChildren().add(row);
        }
    }

    private void openAttackView(combatAction action) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/msservices/geopolitik/views/combatViews/attackView.fxml"));
            Parent root = loader.load();
            AttackController controller = loader.getController();
            controller.setCombatAction(action);
            controller.setCountryData(countryId, countryName);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(botonAtras.getScene().getWindow());
            stage.setTitle(action.getName());
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void launchAttack() {
        if (toAttackQuantity <= 0) {
            showAlert(Alert.AlertType.WARNING, "Sin armas seleccionadas",
                    "Selecciona fuerzas disponibles en tus provincias para indicar con cuánto atacar.");
            return;
        }

        // The actions list only indicates which combatFunctions class to use.
        Class<?> combatClass = actionClass != null ? actionClass : (action != null ? action.getActionClass() : null);
        if (combatClass == null || !options.class.isAssignableFrom(combatClass)) {
            String motivo = combatClass == null
                    ? "Esta acción no tiene asignada una clase de ataque de combatFunctions."
                    : "La clase " + combatClass.getSimpleName() + " aún no implementa options.";
            showAlert(Alert.AlertType.INFORMATION, "Ataque no disponible",
                    motivo + " De momento solo se pueden realizar los ataques de las clases con options.");
            return;
        }

        options combatOptions;
        try {
            combatOptions = (options) combatClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error de ataque",
                    "No se pudo instanciar la clase de ataque " + combatClass.getSimpleName() + ".");
            return;
        }

        if (esObjetivoInfraestructura(selectedObjective)) {
            if (!puedeDestruirInfraestructura()) {
                mostrarAvisoArmaInfraestructura();
                return;
            }
            if (totalSeleccionInfra(selectedObjective) <= 0) {
                String civil = "CIVIL_INFRA".equals(selectedObjective) ? "civiles" : "militares";
                abrirVentanaInfraestructuras(selectedObjective,
                        "Selecciona cuántas infraestructuras " + civil + " quieres atacar (pulsa +) y acepta.");
                return;
            }
        }

        // Stats and ratios do not exist in the database yet: stats/ratios and airDefensesStats stay 0.
        int[] bajas;
        int infId = 0;
        int objetiveQuantity = 0;
        List<InfraestructuraFijada> infraFijadaLanzada = List.of();
        try {
            switch (selectedObjective) {
                case "MILITARY_OBJECTIVES" -> bajas = combatOptions.attackMilitaryObjetives(0, 0);
                case "CIVILIANS" -> bajas = new int[]{combatOptions.attackCivilians(0, 0, 0)};
                default -> {
                    List<InfraestructuraFijada> procesadas = new ArrayList<>();
                    for (InfraestructuraFijada f : seleccionInfraFijadaActual()) {
                        int destruidas = combatOptions.attackInfraestruture(f.idInfra(), 0, f.quantity());
                        procesadas.add(f.withDestruidas(Math.max(0, destruidas)));
                    }
                    infraFijadaLanzada = procesadas;
                    infId = procesadas.isEmpty() ? 0 : procesadas.get(0).idInfra();
                    objetiveQuantity = procesadas.stream().mapToInt(InfraestructuraFijada::quantity).sum();
                    bajas = new int[0];
                }
            }
        } catch (RuntimeException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error al ejecutar ataque",
                    "La clase " + combatClass.getSimpleName() + " produjo un error al ejecutar el ataque.");
            return;
        }
        if (bajas == null) {
            bajas = new int[0];
        }

        attackQueries queries = new attackQueries(DatabaseConnection.getInstance().getConnection());
        int weaponId = action != null ? action.getIdWeapon() : 0;
        String weaponName = queries.getWeaponName(weaponId);
        String actionName = action != null ? action.getName() : "Ataque";
        combatResults.AttackType tipo = attackTypeFor(selectedObjective);

        operationData operacion = new operationData(ORIGIN_COUNTRY_ID, countryId, "Israel", countryName,
                actionName, combatClass, tipo, selectedObjective, infId, objetiveQuantity,
                weaponId, weaponName, toAttackQuantity, 0, 0, bajas, infraFijadaLanzada);
        operacion.addResult(new combatResults.Resultado(bajas, weaponId, weaponName, toAttackQuantity, tipo));
        operationData.registrar(operacion);
        showAlert(Alert.AlertType.INFORMATION, "Ataque lanzado", buildResultMessage(operacion));
    }

    private combatResults.AttackType attackTypeFor(String key) {
        return switch (key == null ? "" : key) {
            case "MILITARY_OBJECTIVES" -> combatResults.AttackType.MILITARY_OBJECTIVES;
            case "CIVILIANS" -> combatResults.AttackType.CIVILIANS;
            case "MILITARY_INFRA" -> combatResults.AttackType.MILITARY_INFRASTRUCTURE;
            default -> combatResults.AttackType.CIVIL_INFRASTRUCTURE;
        };
    }

    /** Message of the existing inner window ("Ataque lanzado") with the casualties. */
    public static String buildResultMessage(operationData operacion) {
        StringBuilder sb = new StringBuilder();
        sb.append(operacion.getActionName() != null ? operacion.getActionName() : "Ataque");
        if (operacion.getActionClass() != null) {
            sb.append(" (").append(operacion.getActionClass().getSimpleName()).append(')');
        }
        sb.append(" lanzado con ").append(formatFunctions.formatNumber(operacion.getWeaponQuantity(), 0))
                .append(" unidades.\n");
        sb.append("Tipo de ataque: ").append(nombreTipoEstatico(operacion.getAttackType())).append('\n');
        sb.append("Armamento usado: ").append(operacion.getWeaponName())
                .append(" x").append(formatFunctions.formatNumber(operacion.getWeaponQuantity(), 0)).append('\n');

        List<InfraestructuraFijada> fijadas = operacion.getInfraestructurasFijadas();
        if (!fijadas.isEmpty()) {
            sb.append("Infraestructuras fijadas:\n");
            for (InfraestructuraFijada infra : fijadas) {
                sb.append("- ").append(infra.infraName())
                        .append(" (").append(infra.provinceName())
                        .append(", id ").append(infra.idInfra()).append("): objetivos ")
                        .append(formatFunctions.formatNumber(infra.quantity(), 0))
                        .append(", destruidas ").append(formatFunctions.formatNumber(infra.destruidas(), 0))
                        .append('\n');
            }
            sb.append("Infraestructuras destruidas: ")
                    .append(formatFunctions.formatNumber(operacion.getInfraestructurasDestruidas(), 0))
                    .append(" de ").append(formatFunctions.formatNumber(operacion.getObjetiveQuantity(), 0))
                    .append('\n');
        }

        sb.append("Bajas totales: ").append(formatFunctions.formatNumber(operacion.getTotalCasualties(), 0));

        List<combatResults.Resultado> resultados = operacion.getResultados();
        StringBuilder detalle = new StringBuilder();
        if (resultados.isEmpty()) {
            detalle.append(detalleBajas(operacion.getAttackType(), operacion.getCasualties()));
        } else {
            for (combatResults.Resultado resultado : resultados) {
                detalle.append(detalleBajas(resultado.getAttackType(), resultado.getCasualties()));
            }
        }
        if (detalle.length() > 0) {
            sb.append("\n\nDetalle de bajas:\n").append(detalle);
        } else if (fijadas.isEmpty()) {
            sb.append("\nSin bajas registradas.");
        }
        return sb.toString();
    }

    private static String detalleBajas(combatResults.AttackType tipo, int[] bajas) {
        StringBuilder detalle = new StringBuilder();
        if (tipo == combatResults.AttackType.MILITARY_OBJECTIVES) {
            for (int i = 0; i < bajas.length; i++) {
                if (bajas[i] != 0) {
                    if (detalle.length() > 0) detalle.append('\n');
                    String arma = nombreArmaEstatico(i + 1);
                    detalle.append("- Arma #").append(i + 1)
                            .append(arma != null ? " (" + arma + ")" : "")
                            .append(": ").append(formatFunctions.formatNumber(bajas[i], 0)).append(" bajas");
                }
            }
        } else {
            int total = 0;
            for (int n : bajas) total += n;
            if (total != 0) {
                detalle.append("- ").append(nombreTipoEstatico(tipo)).append(": ")
                        .append(formatFunctions.formatNumber(total, 0)).append(" bajas");
            }
        }
        return detalle.toString();
    }

    private static String nombreArmaEstatico(int idWeapon) {
        return new attackQueries(DatabaseConnection.getInstance().getConnection()).getWeaponName(idWeapon);
    }

    private static String nombreTipoEstatico(combatResults.AttackType tipo) {
        if (tipo == null) return "Desconocido";
        return switch (tipo) {
            case MILITARY_OBJECTIVES -> "Objetivos militares";
            case CIVILIANS -> "Civiles";
            case CIVIL_INFRASTRUCTURE -> "Infraestructura civil";
            case MILITARY_INFRASTRUCTURE -> "Infraestructura militar";
        };
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        Label contenido = new Label(message);
        contenido.setWrapText(true);
        contenido.setMaxWidth(460);
        alert.getDialogPane().setContent(contenido);
        Window owner = getWindow();
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.showAndWait();
    }

    private Window getWindow() {
        if (botonCancelar != null && botonCancelar.getScene() != null) {
            return botonCancelar.getScene().getWindow();
        }
        if (botonAtras != null && botonAtras.getScene() != null) {
            return botonAtras.getScene().getWindow();
        }
        return null;
    }

    @Override
    public void goBack() {
        Window window = getWindow();
        if (window instanceof Stage stage) {
            stage.close();
        }
    }

    @Override
    public void goAhead() {
    }
}
