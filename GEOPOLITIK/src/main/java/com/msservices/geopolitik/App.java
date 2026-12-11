package com.msservices.geopolitik;

import com.msservices.geopolitik.i18n.I18n;
import com.msservices.geopolitik.init.loadGlobalVariables;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        loadGlobalVariables.load();

        Screen screen = Screen.getPrimary();
        double screenWidth = screen.getVisualBounds().getWidth();
        double screenHeight = screen.getVisualBounds().getHeight();

        FXMLLoader loader = I18n.loader(getClass().getResource("views/mainView.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle(I18n.text("app.title"));
        stage.setScene(scene);

        // Size the window (decorations included), not the scene, so the bottom
        // status bar is not hidden behind the taskbar.
        stage.setWidth(screenWidth);
        stage.setHeight(screenHeight);
        stage.setX(screen.getVisualBounds().getMinX());
        stage.setY(screen.getVisualBounds().getMinY());

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
