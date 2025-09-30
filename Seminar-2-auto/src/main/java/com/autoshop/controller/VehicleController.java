// src/main/java/com/autoshop/controller/VehicleController.java
package com.autoshop.controller;

import com.autoshop.model.entities.Client;
import com.autoshop.model.entities.Vehicle;
import com.autoshop.model.manager.AutoShopManager;
import com.autoshop.util.AlertUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.Year;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class VehicleController implements Initializable {

    @FXML private TableView<Vehicle> vehiclesTable;
    @FXML private TableColumn<Vehicle, Integer> idColumn;
    @FXML private TableColumn<Vehicle, String> licensePlateColumn;
    @FXML private TableColumn<Vehicle, String> brandColumn;
    @FXML private TableColumn<Vehicle, String> modelColumn;
    @FXML private TableColumn<Vehicle, String> yearColumn;
    @FXML private TableColumn<Vehicle, String> ownerColumn;

    @FXML private TextField searchField;
    @FXML private TextField licensePlateField;
    @FXML private TextField brandField;
    @FXML private TextField modelField;
    @FXML private TextField yearField;
    @FXML private TextField vinField;
    @FXML private TextField colorField;
    @FXML private ComboBox<Client> ownerCombo;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;

    private AutoShopManager manager;
    private ObservableList<Vehicle> vehiclesData;
    private Vehicle selectedVehicle;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        vehiclesData = FXCollections.observableArrayList();
        vehiclesTable.setItems(vehiclesData);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        vehiclesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, v) -> onVehicleSelected(v));
        searchField.textProperty().addListener((obs, old, query) -> searchVehicles(query));
    }

    public void setManager(AutoShopManager manager) {
        this.manager = manager;
        loadVehiclesData();
        loadClientsIntoCombo();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        licensePlateColumn.setCellValueFactory(new PropertyValueFactory<>("licensePlate"));
        brandColumn.setCellValueFactory(new PropertyValueFactory<>("brand"));
        modelColumn.setCellValueFactory(new PropertyValueFactory<>("model"));
        yearColumn.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(v.getValue().getYear().toString()));
        ownerColumn.setCellValueFactory(v -> new javafx.beans.property.SimpleStringProperty(
                v.getValue().getOwner() != null ? v.getValue().getOwner().getFullName() : "—"
        ));
    }

    private void loadVehiclesData() {
        if (manager != null) {
            vehiclesData.setAll(manager.getAllVehicles());
        }
    }

    private void loadClientsIntoCombo() {
        if (manager != null) {
            ownerCombo.setItems(FXCollections.observableArrayList(manager.getAllClients()));
        }
    }

    private void onVehicleSelected(Vehicle vehicle) {
        this.selectedVehicle = vehicle;
        if (vehicle != null) {
            licensePlateField.setText(vehicle.getLicensePlate());
            brandField.setText(vehicle.getBrand());
            modelField.setText(vehicle.getModel());
            yearField.setText(String.valueOf(vehicle.getYear().getValue()));
            vinField.setText(vehicle.getVin());
            colorField.setText(vehicle.getColor());
            ownerCombo.setValue(vehicle.getOwner());
            updateButton.setDisable(false);
            deleteButton.setDisable(false);
        } else {
            clearForm();
        }
    }

    @FXML
    private void handleAddVehicle() {
        if (validateForm()) {
            Vehicle v = new Vehicle();
            v.setLicensePlate(licensePlateField.getText().trim());
            v.setBrand(brandField.getText().trim());
            v.setModel(modelField.getText().trim());
            v.setYear(Year.of(Integer.parseInt(yearField.getText().trim())));
            v.setVin(vinField.getText().trim());
            v.setColor(colorField.getText().trim());
            v.setOwner(ownerCombo.getValue());

            manager.addVehicle(v);
            loadVehiclesData();
            clearForm();
            AlertUtils.showInfo("Успех", "Автомобиль добавлен");
        }
    }

    @FXML
    private void handleUpdateVehicle() {
        if (selectedVehicle != null && validateForm()) {
            selectedVehicle.setLicensePlate(licensePlateField.getText().trim());
            selectedVehicle.setBrand(brandField.getText().trim());
            selectedVehicle.setModel(modelField.getText().trim());
            selectedVehicle.setYear(Year.of(Integer.parseInt(yearField.getText().trim())));
            selectedVehicle.setVin(vinField.getText().trim());
            selectedVehicle.setColor(colorField.getText().trim());
            selectedVehicle.setOwner(ownerCombo.getValue());

            manager.updateVehicle(selectedVehicle);
            loadVehiclesData();
            AlertUtils.showInfo("Успех", "Автомобиль обновлён");
        }
    }

    @FXML
    private void handleDeleteVehicle() {
        if (selectedVehicle != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Удаление");
            confirm.setHeaderText("Вы уверены?");
            confirm.setContentText("Автомобиль \"" + selectedVehicle.getBrand() + " " + selectedVehicle.getModel() + "\" будет удалён.");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                manager.deleteVehicle(selectedVehicle.getId());
                loadVehiclesData();
                clearForm();
                AlertUtils.showInfo("Успех", "Автомобиль удалён");
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        vehiclesTable.getSelectionModel().clearSelection();
    }

    private void clearForm() {
        licensePlateField.clear();
        brandField.clear();
        modelField.clear();
        yearField.clear();
        vinField.clear();
        colorField.clear();
        ownerCombo.setValue(null);
        selectedVehicle = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void searchVehicles(String query) {
        if (query == null || query.trim().isEmpty()) {
            loadVehiclesData();
        } else {
            vehiclesData.setAll(manager.getAllVehicles().stream()
                    .filter(v -> v.getLicensePlate().toLowerCase().contains(query.toLowerCase()) ||
                            v.getBrand().toLowerCase().contains(query.toLowerCase()) ||
                            (v.getOwner() != null && v.getOwner().getFullName().toLowerCase().contains(query.toLowerCase())))
                    .collect(Collectors.toList()));
        }
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        if (licensePlateField.getText().trim().isEmpty()) errors.append("• Гос. номер обязателен\n");
        if (brandField.getText().trim().isEmpty()) errors.append("• Марка обязательна\n");
        if (modelField.getText().trim().isEmpty()) errors.append("• Модель обязательна\n");
        if (yearField.getText().trim().isEmpty()) {
            errors.append("• Год выпуска обязателен\n");
        } else {
            try {
                int y = Integer.parseInt(yearField.getText().trim());
                if (y < 1900 || y > java.time.Year.now().getValue() + 1) {
                    errors.append("• Неверный год выпуска\n");
                }
            } catch (NumberFormatException e) {
                errors.append("• Год — только цифры\n");
            }
        }
        if (errors.length() > 0) {
            AlertUtils.showError("Ошибка валидации", "Исправьте поля:", errors.toString(), null);
            return false;
        }
        return true;
    }
}