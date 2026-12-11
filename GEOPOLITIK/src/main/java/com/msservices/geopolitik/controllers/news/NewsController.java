package com.msservices.geopolitik.controllers.news;

import com.msservices.geopolitik.functions.iconHelper;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class NewsController implements interaction {

    @FXML
    private ImageView iconSuperior;

    @FXML
    private Button labelAnterior;

    @FXML
    private Button labelSiguiente;

    @FXML
    private VBox listaRegistros;

    @FXML
    private Button botonAtras;

    @FXML
    public void onFechaAnteriorClick() {
    }

    @FXML
    public void onFechaClick() {
    }

    @FXML
    public void onFechaSiguienteClick() {
    }

    @FXML
    public void initialize() {
        if (iconSuperior != null) {
            iconSuperior.setImage(loadImages.getIcon("news"));
        }
        if (labelAnterior != null) {
            labelAnterior.setGraphic(iconHelper.createVectorIcon(iconHelper.SVG_CHEVRON_LEFT, 14, Color.web("#f4eed6")));
        }
        if (labelSiguiente != null) {
            labelSiguiente.setGraphic(iconHelper.createVectorIcon(iconHelper.SVG_CHEVRON_RIGHT, 14, Color.web("#f4eed6")));
        }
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
