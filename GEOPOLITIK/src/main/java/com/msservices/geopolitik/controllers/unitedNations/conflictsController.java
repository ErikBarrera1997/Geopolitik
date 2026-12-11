package com.msservices.geopolitik.controllers.unitedNations;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries.Conflict;
import com.msservices.geopolitik.connection.queries.unitedNationsQueries.ConflictParticipant;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class conflictsController implements interaction {

    @FXML
    private Label conflictsIcon;

    @FXML
    private Label titleLabel;

    @FXML
    private VBox conflictList;

    @FXML
    private Button backButton;

    @FXML
    public void initialize() {
        if (conflictsIcon != null) {
            Image img = loadImages.getIcon("military_actions");
            if (img != null) {
                ImageView iv = new ImageView(img);
                iv.setFitWidth(28);
                iv.setFitHeight(28);
                iv.setPreserveRatio(true);
                conflictsIcon.setGraphic(iv);
            }
        }
        backButton.setOnAction(e -> goBack());
        loadConflicts();
    }

    private void loadConflicts() {
        conflictList.getChildren().clear();
        unitedNationsQueries queries = new unitedNationsQueries(DatabaseConnection.getInstance().getConnection());
        List<Conflict> conflicts = queries.getActiveConflicts();

        if (conflicts.isEmpty()) {
            conflictList.getChildren().add(buildEmptyLabel("No hay conflictos activos actualmente."));
            return;
        }

        for (Conflict conflict : conflicts) {
            conflictList.getChildren().add(buildRow(conflict));
        }
    }

    private VBox buildRow(Conflict conflict) {
        VBox row = new VBox(4);
        row.getStyleClass().add("fila-conflicto");

        Label nameLabel = new Label(conflict.conflictName());
        nameLabel.getStyleClass().add("nombre-fila");

        Label statusLabel = new Label(statusText(conflict.status()));
        statusLabel.getStyleClass().add("estado-fila");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox header = new HBox(8);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getChildren().addAll(buildIcon(loadImages.getIcon("military_actions")), nameLabel, headerSpacer, statusLabel);

        HBox participantsBox = new HBox(10);
        participantsBox.setAlignment(Pos.CENTER_LEFT);

        Map<Integer, List<ConflictParticipant>> factions = new LinkedHashMap<>();
        for (ConflictParticipant participant : conflict.participants()) {
            factions.computeIfAbsent(participant.faction(), faction -> new ArrayList<>()).add(participant);
        }

        boolean firstFaction = true;
        for (List<ConflictParticipant> factionParticipants : factions.values()) {
            if (!firstFaction) {
                Label versusLabel = new Label("vs");
                versusLabel.getStyleClass().add("separador-fila");
                versusLabel.setAlignment(Pos.CENTER);
                participantsBox.getChildren().add(versusLabel);
            }
            participantsBox.getChildren().add(buildFactionBox(factionParticipants));
            firstFaction = false;
        }

        Region participantsSpacer = new Region();
        HBox.setHgrow(participantsSpacer, Priority.ALWAYS);
        participantsBox.getChildren().add(participantsSpacer);

        Label infoLabel = new Label("Inicio: turno " + conflict.gotInto() + " · Bajas: " + totalCasualties(conflict));
        infoLabel.getStyleClass().add("detalle-fila");
        participantsBox.getChildren().add(infoLabel);

        row.getChildren().addAll(header, participantsBox);
        return row;
    }

    private VBox buildFactionBox(List<ConflictParticipant> participants) {
        VBox factionBox = new VBox(3);
        factionBox.setAlignment(Pos.CENTER_LEFT);

        for (ConflictParticipant participant : participants) {
            HBox participantRow = new HBox(6);
            participantRow.setAlignment(Pos.CENTER_LEFT);
            participantRow.getChildren().addAll(
                    buildFlag(participant.countryId()),
                    buildNameLabel(participant.countryName()),
                    buildCasualtiesLabel(participant.casualties())
            );
            factionBox.getChildren().add(participantRow);
        }
        return factionBox;
    }

    private Label buildCasualtiesLabel(int casualties) {
        Label label = new Label(casualties == 1 ? "1 baja" : casualties + " bajas");
        label.getStyleClass().add("bajas-fila");
        return label;
    }

    private int totalCasualties(Conflict conflict) {
        int total = 0;
        for (ConflictParticipant participant : conflict.participants()) {
            total += participant.casualties();
        }
        return total;
    }

    private String statusText(String status) {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "CURRENT" -> "EN CURSO";
            case "SUSPENDED" -> "SUSPENDIDO";
            case "FINISHED" -> "FINALIZADO";
            case "DRAW" -> "EMPATE";
            default -> status;
        };
    }

    private ImageView buildFlag(int countryId) {
        ImageView flagView = new ImageView();
        flagView.setFitWidth(24);
        flagView.setFitHeight(16);
        flagView.setPreserveRatio(true);

        var flag = loadFlags.getFlags(countryId);
        if (flag != null) {
            flagView.setImage(new Image(flag.path(), 24, 16, true, true));
        }
        return flagView;
    }

    private ImageView buildIcon(Image icon) {
        ImageView iconView = new ImageView();
        iconView.setFitWidth(20);
        iconView.setFitHeight(20);
        iconView.setPreserveRatio(true);
        if (icon != null) {
            iconView.setImage(icon);
        }
        return iconView;
    }

    private Label buildNameLabel(String name) {
        Label label = new Label(name == null ? "" : name);
        label.getStyleClass().add("nombre-fila");
        return label;
    }

    private Label buildEmptyLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("lista-vacia");
        return label;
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
