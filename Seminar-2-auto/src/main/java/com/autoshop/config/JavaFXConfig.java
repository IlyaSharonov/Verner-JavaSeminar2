package com.autoshop.config;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class JavaFXConfig {

    public static void initialize(Stage primaryStage) {
        try {
            // Загружаем главное окно из FXML
            Parent root = FXMLLoader.load(Objects.requireNonNull(
                    JavaFXConfig.class.getResource("/com/autoshop/view/fxml/MainView.fxml")
            ));

            Scene scene = new Scene(root, 1200, 800);

            // Подключаем CSS
            scene.getStylesheets().add(Objects.requireNonNull(
                    JavaFXConfig.class.getResource("/com/autoshop/view/css/main.css")
            ).toExternalForm());

            primaryStage.setTitle("Автомастерская - Система управления");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);
            primaryStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Ошибка загрузки FXML: " + e.getMessage());
        }
    }
}