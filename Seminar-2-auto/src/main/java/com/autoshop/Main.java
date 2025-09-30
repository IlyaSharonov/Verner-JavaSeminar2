package com.autoshop;

import com.autoshop.controller.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/autoshop/view/fxml/MainView.fxml"));
            Parent root = loader.load();

            // Получаем контроллер и передаем stage
            MainController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 1200, 800);
            primaryStage.setTitle("Автомастерская - Система управления");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(700);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            // Создаем простое окно в случае ошибки
            Scene errorScene = new Scene(new javafx.scene.control.Label(
                    "Ошибка загрузки интерфейса: " + e.getMessage()
            ), 600, 400);
            primaryStage.setScene(errorScene);
            primaryStage.show();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}