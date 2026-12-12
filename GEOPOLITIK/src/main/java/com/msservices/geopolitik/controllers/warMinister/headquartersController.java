package com.msservices.geopolitik.controllers.warMinister;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.militaryQueries;
import com.msservices.geopolitik.connection.queries.militaryQueries.ProvinceForce;
import com.msservices.geopolitik.connection.queries.militaryQueries.ProvinceInfrastructure;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries.Conflict;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries.ConflictParticipant;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class headquartersController implements interaction {

    private static final int PLAYER_COUNTRY_ID = 11;

    @FXML private Label headquartersIcon;
    @FXML private Label titleLabel;
    @FXML private ComboBox<String> frontsComboBox;
    @FXML private ComboBox<String> warCouncilComboBox;
    @FXML private VBox situationList;
    @FXML private Label eventIcon;
    @FXML private ImageView iconBajas;
    @FXML private ImageView iconBajasEnemigas;
    @FXML private Label casualtiesValueLabel;
    @FXML private Label enemyCasualtiesValueLabel;
    @FXML private Label detailsLabel;
    @FXML private Button backButton;

    private final Map<String, List<ProvinceForce>> fuerzasPorProvincia = new LinkedHashMap<>();
    private final Map<String, List<ProvinceInfrastructure>> infraPorProvincia = new LinkedHashMap<>();
    private List<Conflict> conflicts = List.of();
    private String pendingProvince;

    @FXML
    public void initialize() {
        backButton.setOnAction(e -> goBack());
        applyEmblem();
        applyIcons();
        cargarDatos();
    }

    private void applyEmblem() {
        Image image = loadImages.getIcon("barracks");
        if (image == null) {
            return;
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(34);
        view.setFitHeight(34);
        view.setPreserveRatio(true);
        headquartersIcon.setGraphic(view);
    }

    private void applyIcons() {
        if (eventIcon != null) {
            eventIcon.setGraphic(icon(loadImages.getIcon("military_actions"), 20));
        }
        if (iconBajas != null) {
            iconBajas.setImage(loadImages.getIcon("loses"));
        }
        if (iconBajasEnemigas != null) {
            iconBajasEnemigas.setImage(loadImages.getIcon("military_actions"));
        }
    }

    private ImageView icon(Image image, double size) {
        if (image == null) {
            return null;
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        return view;
    }

    private void cargarDatos() {
        militaryQueries queries = new militaryQueries(DatabaseConnection.getInstance().getConnection());
        for (ProvinceForce force : queries.getForcesByCountry(PLAYER_COUNTRY_ID)) {
            fuerzasPorProvincia.computeIfAbsent(force.provinceName(), k -> new ArrayList<>()).add(force);
        }
        for (ProvinceInfrastructure infra : queries.getMilitaryInfrastructureByCountry(PLAYER_COUNTRY_ID)) {
            infraPorProvincia.computeIfAbsent(infra.provinceName(), k -> new ArrayList<>()).add(infra);
        }

        Set<String> provincias = new LinkedHashSet<>();
        provincias.addAll(fuerzasPorProvincia.keySet());
        provincias.addAll(infraPorProvincia.keySet());

        frontsComboBox.getItems().setAll(provincias);
        frontsComboBox.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                renderSituation(newValue);
            }
        });
        if (!provincias.isEmpty()) {
            frontsComboBox.setValue(provincias.iterator().next());
        } else {
            renderSituation(null);
        }

        unitedNationsQueries un = new unitedNationsQueries(DatabaseConnection.getInstance().getConnection());
        conflicts = un.getActiveConflicts();

        warCouncilComboBox.getItems().clear();
        if (conflicts.isEmpty()) {
            warCouncilComboBox.getItems().add("Sin conflictos activos");
            warCouncilComboBox.setValue("Sin conflictos activos");
            warCouncilComboBox.setDisable(true);
            renderConflict(null);
        } else {
            for (Conflict conflict : conflicts) {
                warCouncilComboBox.getItems().add(conflict.conflictName());
            }
            warCouncilComboBox.valueProperty().addListener((obs, oldValue, newValue) -> {
                Conflict selected = conflicts.stream()
                        .filter(conflict -> conflict.conflictName().equals(newValue))
                        .findFirst()
                        .orElse(null);
                renderConflict(selected);
            });
            warCouncilComboBox.setValue(conflicts.get(0).conflictName());
        }
    }

    private void renderSituation(String provincia) {
        if (situationList == null) return;
        situationList.getChildren().clear();

        if (provincia == null) {
            situationList.getChildren().add(buildRow(null, "Sin frentes registrados"));
            return;
        }

        List<ProvinceForce> fuerzas = fuerzasPorProvincia.getOrDefault(provincia, List.of());
        List<ProvinceInfrastructure> infra = infraPorProvincia.getOrDefault(provincia, List.of());

        if (fuerzas.isEmpty() && infra.isEmpty()) {
            situationList.getChildren().add(buildRow(null, "Sin datos militares para " + provincia));
            return;
        }

        for (ProvinceForce fuerza : fuerzas) {
            situationList.getChildren().add(buildRow(
                    loadImages.getIcon("military_actions"),
                    fuerza.weaponName() + ": " + formatFunctions.formatNumber(fuerza.quantity(), 0) + " unidades"));
        }
        for (ProvinceInfrastructure instalacion : infra) {
            situationList.getChildren().add(buildRow(
                    loadImages.getIcon("barracks"),
                    instalacion.infraName() + " x" + instalacion.quantity()
                            + (instalacion.level() > 0 ? " (nivel " + instalacion.level() + ")" : "")));
        }
    }

    private HBox buildRow(Image image, String text) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-cuartel");

        ImageView view = icon(image, 20);
        if (view != null) {
            row.getChildren().add(view);
        }

        Label label = new Label(text);
        label.setWrapText(true);
        row.getChildren().add(label);
        return row;
    }

    private void renderConflict(Conflict conflict) {
        if (conflict == null) {
            casualtiesValueLabel.setText("0");
            enemyCasualtiesValueLabel.setText("0");
            detailsLabel.setText("No hay conflictos activos en este momento. "
                    + "Las bajas se contabilizarán cuando la partida entre en guerra.");
            return;
        }

        int propias = 0;
        int enemigas = 0;
        List<String> aliados = new ArrayList<>();
        List<String> rivales = new ArrayList<>();

        for (ConflictParticipant participant : conflict.participants()) {
            if (participant.countryId() == PLAYER_COUNTRY_ID) {
                propias += participant.casualties();
            } else {
                enemigas += participant.casualties();
            }
            String nombre = participant.countryName() + " (" + participant.casualties() + " bajas)";
            if (participant.faction() == 2) {
                rivales.add(nombre);
            } else {
                aliados.add(nombre);
            }
        }

        casualtiesValueLabel.setText(formatFunctions.formatNumber(propias, 0));
        enemyCasualtiesValueLabel.setText(formatFunctions.formatNumber(enemigas, 0));

        StringBuilder detalles = new StringBuilder();
        detalles.append("Estado: ").append(conflict.status()).append('\n');
        detalles.append("Nuestro bando: ")
                .append(aliados.isEmpty() ? "sin aliados" : String.join(", ", aliados)).append('\n');
        detalles.append("Bando rival: ")
                .append(rivales.isEmpty() ? "sin datos" : String.join(", ", rivales));
        detailsLabel.setText(detalles.toString());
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
