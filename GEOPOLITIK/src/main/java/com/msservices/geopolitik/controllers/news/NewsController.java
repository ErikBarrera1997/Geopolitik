package com.msservices.geopolitik.controllers.news;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.eventQueries;
import com.msservices.geopolitik.connection.queries.eventQueries.GameEvent;
import com.msservices.geopolitik.functions.iconHelper;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NewsController implements interaction {

    @FXML
    private ImageView iconSuperior;

    @FXML
    private Button labelAnterior;

    @FXML
    private Button labelSiguiente;

    @FXML
    private Label labelFecha;

    @FXML
    private VBox listaRegistros;

    @FXML
    private Button botonAtras;

    private final List<String> fechas = new ArrayList<>();
    private final Map<String, List<GameEvent>> eventosPorFecha = new LinkedHashMap<>();
    private int indiceFecha;

    @FXML
    public void initialize() {
        if (iconSuperior != null) {
            iconSuperior.setImage(loadImages.getIcon("news"));
        }
        if (labelAnterior != null) {
            labelAnterior.setGraphic(iconHelper.createVectorIcon(iconHelper.SVG_CHEVRON_LEFT, 14, Color.web("#f4eed6")));
            labelAnterior.setTooltip(new Tooltip("Período anterior"));
            labelAnterior.setOnAction(e -> onFechaAnteriorClick());
        }
        if (labelSiguiente != null) {
            labelSiguiente.setGraphic(iconHelper.createVectorIcon(iconHelper.SVG_CHEVRON_RIGHT, 14, Color.web("#f4eed6")));
            labelSiguiente.setTooltip(new Tooltip("Período siguiente"));
            labelSiguiente.setOnAction(e -> onFechaSiguienteClick());
        }
        if (botonAtras != null) {
            botonAtras.setOnAction(e -> goBack());
        }
        cargarEventos();
    }

    private void cargarEventos() {
        eventQueries queries = new eventQueries(DatabaseConnection.getInstance().getConnection());
        for (GameEvent event : queries.getEvents()) {
            eventosPorFecha.computeIfAbsent(event.date(), k -> new ArrayList<>()).add(event);
        }
        fechas.addAll(eventosPorFecha.keySet());
        indiceFecha = 0;
        renderPeriodo();
    }

    private void renderPeriodo() {
        if (listaRegistros == null) return;

        listaRegistros.getChildren().clear();

        boolean hayDatos = !fechas.isEmpty();
        actualizarControlesFecha(hayDatos);

        if (!hayDatos) {
            if (labelFecha != null) {
                labelFecha.setText("Sin registros");
            }
            listaRegistros.getChildren().add(buildEmptyLabel(
                    "Todavía no hay acontecimientos registrados. El registro de noticias se llenará "
                            + "cuando el sistema de turnos empiece a generar eventos."));
            return;
        }

        String fecha = fechas.get(indiceFecha);
        if (labelFecha != null) {
            labelFecha.setText(fecha);
        }

        for (GameEvent event : eventosPorFecha.getOrDefault(fecha, List.of())) {
            listaRegistros.getChildren().add(buildRow(event));
        }
    }

    private void actualizarControlesFecha(boolean hayDatos) {
        if (labelAnterior != null) {
            labelAnterior.setDisable(!hayDatos || indiceFecha <= 0);
        }
        if (labelSiguiente != null) {
            labelSiguiente.setDisable(!hayDatos || indiceFecha >= fechas.size() - 1);
        }
        if (labelFecha != null) {
            labelFecha.setDisable(!hayDatos);
        }
    }

    private HBox buildRow(GameEvent event) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-dato");
        row.setMaxWidth(Double.MAX_VALUE);

        ImageView icon = new ImageView(iconFor(event.type()));
        icon.setFitWidth(18);
        icon.setFitHeight(18);
        icon.setPreserveRatio(true);

        Label typeLabel = new Label(etiquetaTipo(event.type()));
        typeLabel.getStyleClass().add("etiqueta-tipo");

        Label descriptionLabel = new Label(event.description());
        descriptionLabel.setWrapText(true);
        descriptionLabel.getStyleClass().add("fila-detalle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(icon, typeLabel, descriptionLabel, spacer);
        return row;
    }

    private javafx.scene.image.Image iconFor(String type) {
        if (type == null) return loadImages.getIcon("news");
        return switch (type) {
            case "Military" -> loadImages.getIcon("military_actions");
            case "Comertial" -> loadImages.getIcon("money");
            default -> loadImages.getIcon("diplomacy");
        };
    }

    private String etiquetaTipo(String type) {
        if (type == null) return "General";
        return switch (type) {
            case "Military" -> "Militar";
            case "Comertial" -> "Comercial";
            case "Diplomatic" -> "Diplomático";
            default -> type;
        };
    }

    private Label buildEmptyLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("lista-vacia");
        label.setWrapText(true);
        label.setMaxWidth(400);
        return label;
    }

    @FXML
    public void onFechaAnteriorClick() {
        if (indiceFecha > 0) {
            indiceFecha--;
            renderPeriodo();
        }
    }

    @FXML
    public void onFechaClick() {
        renderPeriodo();
    }

    @FXML
    public void onFechaSiguienteClick() {
        if (indiceFecha < fechas.size() - 1) {
            indiceFecha++;
            renderPeriodo();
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
}
