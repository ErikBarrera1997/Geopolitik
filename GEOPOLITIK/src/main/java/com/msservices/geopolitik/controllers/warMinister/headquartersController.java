package com.msservices.geopolitik.controllers.warMinister;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.defenseQueries.ArmyUnit;
import com.msservices.geopolitik.connection.queries.weaponQueries;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class headquartersController implements interaction {

    private static final List<String> BRANCH_ORDER = List.of("tierra", "aire", "mar");
    private static final String OTHER_BRANCH = "otras";

    @FXML private Label headquartersIcon;
    @FXML private VBox frontsList;
    @FXML private Label frontsValue;
    @FXML private Label unitsValue;
    @FXML private Label elementsValue;
    @FXML private Label moraleValue;
    @FXML private Label detailsLabel;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        backButton.setOnAction(e -> goBack());
        applyEmblem();
    }

    public void setCountryId(int countryId) {
        weaponQueries queries = new weaponQueries(DatabaseConnection.getInstance().getConnection());
        List<ArmyUnit> army = queries.getArmy(countryId);

        Map<String, List<ArmyUnit>> branches = groupByBranch(army);
        fillFronts(branches);
        updateSummary(army, branches);
    }

    private void applyEmblem() {
        Image image = loadImages.getIcon("barracks");
        if (image == null) {
            return;
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(32);
        view.setFitHeight(32);
        view.setPreserveRatio(true);
        headquartersIcon.setGraphic(view);
    }

    private Map<String, List<ArmyUnit>> groupByBranch(List<ArmyUnit> army) {
        Map<String, List<ArmyUnit>> branches = new LinkedHashMap<>();
        branches.put("tierra", new ArrayList<>());
        branches.put("aire", new ArrayList<>());
        branches.put("mar", new ArrayList<>());
        branches.put(OTHER_BRANCH, new ArrayList<>());

        for (ArmyUnit unit : army) {
            String branch = BRANCH_ORDER.contains(unit.type()) ? unit.type() : OTHER_BRANCH;
            branches.get(branch).add(unit);
        }

        branches.values().removeIf(List::isEmpty);
        return branches;
    }

    private void fillFronts(Map<String, List<ArmyUnit>> branches) {
        frontsList.getChildren().clear();

        if (branches.isEmpty()) {
            frontsList.getChildren().add(buildEmptyLabel());
            detailsLabel.setText("No hay unidades desplegadas.");
            return;
        }

        for (Map.Entry<String, List<ArmyUnit>> entry : branches.entrySet()) {
            HBox row = buildFrontRow(entry.getKey(), entry.getValue());
            row.setOnMouseClicked(e -> showBranchDetails(entry.getKey(), entry.getValue()));
            frontsList.getChildren().add(row);
        }

        Map.Entry<String, List<ArmyUnit>> first = branches.entrySet().iterator().next();
        showBranchDetails(first.getKey(), first.getValue());
    }

    private HBox buildFrontRow(String branch, List<ArmyUnit> units) {
        int elements = units.stream().mapToInt(ArmyUnit::totalQuantity).sum();
        String text = branchName(branch)
                + " — " + elementsText(elements)
                + "  |  Moral " + formatFunctions.formatNumber(averageMorale(units), 0) + " %";

        Label label = new Label(text);
        HBox row = new HBox(8, label);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fila-cuartel");
        return row;
    }

    private Label buildEmptyLabel() {
        Label label = new Label("Sin fuerzas registradas");
        label.getStyleClass().add("texto-dato");
        return label;
    }

    private void showBranchDetails(String branch, List<ArmyUnit> units) {
        String detail = units.stream()
                .map(unit -> unit.name() + ": "
                        + elementsText(unit.totalQuantity()) + ", moral "
                        + formatFunctions.formatNumber(unit.avgMorale(), 0) + " %")
                .collect(Collectors.joining("\n"));
        detailsLabel.setText(branchName(branch) + "\n" + detail);
    }

    private void updateSummary(List<ArmyUnit> army, Map<String, List<ArmyUnit>> branches) {
        int elements = army.stream().mapToInt(ArmyUnit::totalQuantity).sum();
        frontsValue.setText(String.valueOf(branches.size()));
        unitsValue.setText(String.valueOf(army.size()));
        elementsValue.setText(formatFunctions.formatNumber(elements, 0));
        moraleValue.setText(formatFunctions.formatNumber(averageMorale(army), 0) + " %");
    }

    private double averageMorale(List<ArmyUnit> units) {
        int elements = units.stream().mapToInt(ArmyUnit::totalQuantity).sum();
        if (elements == 0) {
            return 0;
        }
        double weighted = units.stream()
                .mapToDouble(unit -> unit.avgMorale() * unit.totalQuantity())
                .sum();
        return weighted / elements;
    }

    private String elementsText(int elements) {
        return formatFunctions.formatNumber(elements, 0) + (elements == 1 ? " elemento" : " elementos");
    }

    private String branchName(String branch) {
        return switch (branch) {
            case "tierra" -> "Ejército";
            case "aire" -> "Fuerza aérea";
            case "mar" -> "Marina de guerra";
            default -> "Otras fuerzas";
        };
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
