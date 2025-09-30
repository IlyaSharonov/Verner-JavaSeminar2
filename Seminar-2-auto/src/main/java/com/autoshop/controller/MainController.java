package com.autoshop.controller;

import com.autoshop.model.manager.AutoShopManager;
import com.autoshop.service.FileManager;
import com.autoshop.service.JSONManager;
import com.autoshop.util.FileUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import com.autoshop.util.AlertUtils;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML
    private StackPane contentPane;

    private AutoShopManager manager;
    private FileManager fileManager;
    private JSONManager jsonManager;
    private Stage primaryStage;
    private File lastLoadedFile;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        this.manager = new AutoShopManager();
        this.fileManager = new FileManager();
        this.jsonManager = new JSONManager();
        showDashboard();
        System.out.println("MainController initialized with sample data");
    }

    public void setPrimaryStage(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    @FXML
    private void showDashboard() {
        loadContent("/com/autoshop/view/fxml/DashboardView.fxml");
    }

    @FXML
    private void showClients() {
        loadContent("/com/autoshop/view/fxml/ClientView.fxml");
    }

    @FXML
    private void showVehicles() {
        loadContent("/com/autoshop/view/fxml/VehicleView.fxml");
    }

    @FXML
    private void showServices() {
        loadContent("/com/autoshop/view/fxml/ServiceView.fxml");
    }

    @FXML
    private void showEmployees() {
        loadContent("/com/autoshop/view/fxml/EmployeeView.fxml");
    }

    @FXML
    private void showAppointments() {
        loadContent("/com/autoshop/view/fxml/AppointmentView.fxml");
    }

    @FXML
    private void saveToTxt() {
        String fileName = FileUtils.generateFileName("autoshop-data", "txt");
        File file = FileUtils.showSaveDialog(primaryStage, "Сохранить данные в TXT", fileName);

        if (file != null) {
            try {
                fileManager.saveToFile(manager, file.getAbsolutePath());
                showAlert("Успех", "Данные успешно сохранены в файл: " + file.getName());
            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка сохранения: " + e.getMessage());
            }
        }
    }

    @FXML
    private void loadFromTxt() {
        File file = FileUtils.showOpenDialog(primaryStage, "Загрузить данные из TXT");

        if (file != null) {
            try {
                // Проверяем формат файла
                if (!fileManager.isValidFileFormat(file.getAbsolutePath())) {
                    showAlert("Ошибка", "Файл имеет неверный формат или поврежден");
                    return;
                }

                this.manager = fileManager.loadFromFile(file.getAbsolutePath());
                this.lastLoadedFile = file;
                showAlert("Успех", "Данные успешно загружены из файла: " + file.getName());

                // Перезагружаем текущий вид
                showClients();

            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка загрузки: " + e.getMessage());
            }
        }
    }

    @FXML
    private void loadLastTxt() {
        if (lastLoadedFile != null && lastLoadedFile.exists()) {
            try {
                this.manager = fileManager.loadFromFile(lastLoadedFile.getAbsolutePath());
                showAlert("Успех", "Данные успешно загружены из последнего файла: " + lastLoadedFile.getName());
                showClients();
            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка загрузки последнего файла: " + e.getMessage());
            }
        } else {
            showAlert("Информация", "Нет информации о последнем загруженном файле");
        }
    }

    @FXML
    private void saveToJson() {
        String fileName = FileUtils.generateFileName("autoshop-data", "json");
        File file = FileUtils.showSaveDialog(primaryStage, "Сохранить данные в JSON", fileName);

        if (file != null) {
            try {
                jsonManager.saveToJSON(manager, file.getAbsolutePath());
                AlertUtils.showInfo("Успех", "Данные успешно сохранены в JSON: " + file.getName());
            } catch (Exception e) {
                AlertUtils.showError("Ошибка", "Ошибка сохранения JSON",
                        "Не удалось сохранить данные в JSON файл", e);
            }
        }
    }

    @FXML
    private void loadFromJson() {
        File file = FileUtils.showOpenDialog(primaryStage, "Загрузить данные из JSON");

        if (file != null) {
            try {
                this.manager = jsonManager.loadFromJSON(file.getAbsolutePath());
                this.lastLoadedFile = file;
                AlertUtils.showInfo("Успех", "Данные успешно загружены из JSON: " + file.getName());
                showClients();
            } catch (Exception e) {
                AlertUtils.showError("Ошибка", "Ошибка загрузки JSON",
                        "Не удалось загрузить данные из JSON файла", e);
            }
        }
    }

    @FXML
    private void loadLastJson() {
        if (lastLoadedFile != null && lastLoadedFile.exists() &&
                FileUtils.isJsonFile(lastLoadedFile)) {
            try {
                this.manager = jsonManager.loadFromJSON(lastLoadedFile.getAbsolutePath());
                showAlert("Успех", "Данные успешно загружены из последнего JSON: " + lastLoadedFile.getName());
                showClients();
            } catch (Exception e) {
                showAlert("Ошибка", "Ошибка загрузки последнего JSON: " + e.getMessage());
            }
        } else {
            showAlert("Информация", "Нет информации о последнем загруженном JSON файле");
        }
    }

    @FXML
    private void exitApplication() {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Выход");
        confirmation.setHeaderText("Подтверждение выхода");
        confirmation.setContentText("Вы уверены, что хотите выйти из приложения?");

        if (confirmation.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            System.exit(0);
        }
    }

    private void loadContent(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent content = loader.load();


            // Передаем менеджер данных в контроллер
            Object controller = loader.getController();
            if (controller instanceof DashboardController) {
                ((DashboardController) controller).setManager(manager);
            }

            if (controller instanceof ClientController) {
                ((ClientController) controller).setManager(manager);
            }

            if (controller instanceof ServiceController) {
                ((ServiceController) controller).setManager(manager);
            }
            if (controller instanceof EmployeeController) {
                ((EmployeeController) controller).setManager(manager);
            } else if (controller instanceof VehicleController) {
                ((VehicleController) controller).setManager(manager);
            }
            if (controller instanceof AppointmentController) {
                ((AppointmentController) controller).setManager(manager);
            }


            contentPane.getChildren().clear();
            contentPane.getChildren().add(content);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить раздел: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public AutoShopManager getManager() {
        return manager;
    }
}