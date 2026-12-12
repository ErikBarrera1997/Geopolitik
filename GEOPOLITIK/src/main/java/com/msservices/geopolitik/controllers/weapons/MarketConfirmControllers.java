package com.msservices.geopolitik.controllers.weapons;

import com.msservices.geopolitik.connection.DatabaseConnection;
import com.msservices.geopolitik.connection.queries.countryQueries;
import com.msservices.geopolitik.functions.formatFunctions;
import com.msservices.geopolitik.functions.iconHelper;
import com.msservices.geopolitik.functions.infoDialog;
import com.msservices.geopolitik.init.loadImages;
import com.msservices.geopolitik.init.loadWeapons;
import com.msservices.geopolitik.interfaces.interaction;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.List;

public class MarketConfirmControllers implements interaction {

    @FXML
    private VBox listaElementos;

    @FXML
    private Label lblCosto;

    @FXML
    private Label lblIngresos;

    @FXML
    private Label lblTotal;

    @FXML
    private Button botonComprar;

    @FXML
    private Button botonCancelar;

    @FXML
    private Button botonReset;

    private Stage stage;
    private boolean resetCart = false;

    @FXML
    public void initialize() {
        if (botonReset != null) {
            botonReset.setGraphic(iconHelper.createVectorIcon(iconHelper.SVG_RESET, 14, Color.web("#f4eed6")));
            botonReset.setTooltip(new Tooltip("Vaciar elementos seleccionados del carrito"));
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public boolean isResetCart() {
        return resetCart;
    }

    @FXML
    private void onResetClick() {
        resetCart = true;
        if (stage != null) {
            stage.close();
        }
    }

    public void setCartData(List<Integer> weaponIndices, List<Integer> quantities, int countryId) {
        listaElementos.getChildren().clear();

        double total = 0;
        for (int i = 0; i < weaponIndices.size(); i++) {
            int index = weaponIndices.get(i);
            String name = loadWeapons.getWeaponName(index);
            double unitCost = loadWeapons.getWeaponCost(index);
            int qty = quantities.get(i);
            double subtotal = unitCost * qty;
            total += subtotal;

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(4, 6, 4, 6));
            row.getStyleClass().add("fila-accion");

            Image img = loadImages.getWeaponImage(name);
            ImageView icon = new ImageView();
            if (img != null) {
                icon.setImage(img);
            }
            icon.setFitWidth(32);
            icon.setFitHeight(32);

            Label lblName = new Label(name);
            lblName.getStyleClass().add("confirm-item-name");
            lblName.setPrefWidth(140);

            Label lblQty = new Label("x" + qty);
            lblQty.getStyleClass().add("confirm-item-qty");
            lblQty.setPrefWidth(40);

            Label lblSubtotal = new Label("$" + formatFunctions.formatNumber(subtotal, 0));
            lblSubtotal.getStyleClass().add("confirm-item-subtotal");

            row.getChildren().addAll(icon, lblName, lblQty, lblSubtotal);
            row.setMouseTransparent(true);
            listaElementos.getChildren().add(row);
        }

        countryQueries q = new countryQueries(DatabaseConnection.getInstance().getConnection());
        double money = q.getCountryMoney(11);

        lblCosto.setText("$" + formatFunctions.formatNumber(total, 0));
        lblIngresos.setText("$" + formatFunctions.formatNumber(money, 0));

        lblTotal.getStyleClass().removeAll("valor-total", "total-insuficiente");
        if (money < total) {
            lblTotal.setText("No te lo puedes permitir");
            lblTotal.getStyleClass().add("total-insuficiente");
            botonComprar.setDisable(true);
        } else {
            lblTotal.setText("Total: $" + formatFunctions.formatNumber(total, 0));
            lblTotal.getStyleClass().add("valor-total");
            botonComprar.setDisable(false);
        }
    }

    @FXML
    private void onComprarClick() {
        infoDialog.show(botonComprar, "Confirmar la compra", "Compra no disponible",
                "El pedido se ha preparado correctamente, pero la compra todavía no se aplica a la base de datos "
                        + "ni descuenta dinero. Consulta docs/pendientes.md para ver el estado de esta función.");
        if (stage != null) {
            stage.close();
        }
    }

    @Override
    public void goBack() {
        if (stage != null) {
            stage.close();
        }
    }

    @Override
    public void goAhead() {
    }
}
