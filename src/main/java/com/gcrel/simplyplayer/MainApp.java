package com.gcrel.simplyplayer;

import com.gcrel.simplyplayer.controller.MainController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private MainController controller;


    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(MainApp.class.getResource("main_view.fxml"));

        if (fxmlLoader.getLocation() == null) {
            throw new RuntimeException("¡No pude encontrar el archivo FXML! Revisa la ruta.");
        }
        Scene scene = new Scene(fxmlLoader.load(),1000,500);

        this.controller = fxmlLoader.getController();

        stage.setTitle("Simply Player");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() throws Exception {
        if (controller != null) {
            controller.shutdown();
        }
        Platform.exit();
        System.exit(0);

        super.stop();
    }
}
