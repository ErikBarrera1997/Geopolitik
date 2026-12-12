package com.msservices.geopolitik.functions;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/** Small themed modal used for informational messages and "not available" notices. */
public final class infoDialog {

    private infoDialog() {
    }

    public static void show(Node owner, String title, String header, String body) {
        showDialog(owner, title, header, body, false);
    }

    public static boolean confirm(Node owner, String title, String header, String body) {
        return showDialog(owner, title, header, body, true);
    }

    private static boolean showDialog(Node owner, String title, String header, String body, boolean confirmation) {
        final boolean[] accepted = {false};

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        if (owner != null && owner.getScene() != null) {
            stage.initOwner(owner.getScene().getWindow());
        }
        stage.setTitle(title);

        Label headerLabel = new Label(header);
        headerLabel.getStyleClass().add("titulo");
        headerLabel.setWrapText(true);

        Label bodyLabel = new Label(body);
        bodyLabel.getStyleClass().add("texto-dato-claro");
        bodyLabel.setWrapText(true);
        bodyLabel.setMaxWidth(420);

        Button closeButton = new Button(confirmation ? "Confirmar" : "Cerrar");
        closeButton.getStyleClass().add("boton-primario");
        closeButton.setOnAction(e -> {
            accepted[0] = true;
            stage.close();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        HBox actions = new HBox(10, spacer);
        actions.setAlignment(Pos.CENTER_RIGHT);
        if (confirmation) {
            Button cancelButton = new Button("Cancelar");
            cancelButton.getStyleClass().add("boton-secundario");
            cancelButton.setOnAction(e -> stage.close());
            actions.getChildren().add(cancelButton);
        }
        actions.getChildren().add(closeButton);

        VBox root = new VBox(12, headerLabel, bodyLabel, actions);
        root.getStyleClass().add("panel-ventana");
        root.setPadding(new Insets(18));
        root.setPrefWidth(460);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(
                infoDialog.class.getResource("/com/msservices/geopolitik/styles/theme.css").toExternalForm());
        stage.setScene(scene);
        stage.setResizable(false);
        stage.showAndWait();
        return accepted[0];
    }
}
