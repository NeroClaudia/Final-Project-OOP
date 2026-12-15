package com.example.tugasakhirpbo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Titik masuk aplikasi JavaFX: memuat tampilan kasir utama dari hello-view.fxml. */
public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/com/example/tugasakhirpbo/hello-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Kasir Sederhana");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(680);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
