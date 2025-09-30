// src/main/java/com/autoshop/controller/ServiceController.java

package com.autoshop.controller;

import com.autoshop.model.entities.Service;
import com.autoshop.model.manager.AutoShopManager;
import com.autoshop.util.AlertUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ServiceController implements Initializable {

    @FXML private TableView<Service> servicesTable;
    @FXML private TableColumn<Service, Integer> idColumn;
    @FXML private TableColumn<Service, String> nameColumn;
    @FXML private TableColumn<Service, String> descriptionColumn;
    @FXML private TableColumn<Service, String> priceColumn;
    @FXML private TableColumn<Service, String> durationColumn;
    @FXML private TableColumn<Service, String> categoryColumn;

    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private TextArea descriptionArea;
    @FXML private TextField priceField;
    @FXML private TextField durationField;
    @FXML private ComboBox<String> categoryCombo;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;

    private AutoShopManager manager;
    private ObservableList<Service> servicesData;
    private Service selectedService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupCategoryCombo();
        servicesData = FXCollections.observableArrayList();
        servicesTable.setItems(servicesData);

        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        // Обработчик выбора строки
        servicesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newValue) -> {
            onServiceSelected(newValue);
        });

        // Поиск
        searchField.textProperty().addListener((obs, old, query) -> {
            if (query == null || query.trim().isEmpty()) {
                loadServicesData();
            } else {
                servicesData.setAll(manager.getAllServices().stream()
                        .filter(s -> s.getName().toLowerCase().contains(query.toLowerCase()) ||
                                s.getDescription().toLowerCase().contains(query.toLowerCase()))
                        .collect(Collectors.toList()));
            }
        });
    }

    public void setManager(AutoShopManager manager) {
        this.manager = manager;
        loadServicesData();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        priceColumn.setCellValueFactory(s -> new javafx.beans.property.SimpleStringProperty(s.getValue().getFormattedPrice()));
        durationColumn.setCellValueFactory(s -> new javafx.beans.property.SimpleStringProperty(s.getValue().getFormattedDuration()));
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
    }

    private void setupCategoryCombo() {
        categoryCombo.getItems().addAll("ТО", "Ремонт", "Диагностика", "Шиномонтаж", "Другое");
        categoryCombo.setValue("ТО");
    }

    private void loadServicesData() {
        if (manager != null) {
            servicesData.setAll(manager.getAllServices());
        }
    }

    private void onServiceSelected(Service service) {
        this.selectedService = service;
        if (service != null) {
            nameField.setText(service.getName());
            descriptionArea.setText(service.getDescription());
            priceField.setText(String.valueOf(service.getPrice()));
            durationField.setText(String.valueOf(service.getDuration()));
            categoryCombo.setValue(service.getCategory());

            updateButton.setDisable(false);
            deleteButton.setDisable(false);
        } else {
            clearForm();
        }
    }

    @FXML
    private void handleAddService() {
        if (validateForm()) {
            Service service = new Service();
            service.setName(nameField.getText().trim());
            service.setDescription(descriptionArea.getText().trim());
            service.setPrice(Double.parseDouble(priceField.getText().trim()));
            service.setDuration(Integer.parseInt(durationField.getText().trim()));
            service.setCategory(categoryCombo.getValue());

            manager.addService(service);
            loadServicesData();
            clearForm();
            AlertUtils.showInfo("Успех", "Услуга успешно добавлена");
        }
    }

    @FXML
    private void handleUpdateService() {
        if (selectedService != null && validateForm()) {
            selectedService.setName(nameField.getText().trim());
            selectedService.setDescription(descriptionArea.getText().trim());
            selectedService.setPrice(Double.parseDouble(priceField.getText().trim()));
            selectedService.setDuration(Integer.parseInt(durationField.getText().trim()));
            selectedService.setCategory(categoryCombo.getValue());

            manager.updateService(selectedService);
            loadServicesData(); // Обновляем таблицу
            servicesTable.refresh(); // Обновляем отображение (если нужно)
            AlertUtils.showInfo("Успех", "Услуга успешно обновлена");
        }
    }

    @FXML
    private void handleDeleteService() {
        if (selectedService != null) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Подтверждение удаления");
            confirmation.setHeaderText("Вы уверены?");
            confirmation.setContentText("Услуга \"" + selectedService.getName() + "\" будет удалена. Это может повлиять на записи и сотрудников!");
            if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                manager.deleteService(selectedService.getId());
                loadServicesData();
                clearForm();
                AlertUtils.showInfo("Успех", "Услуга удалена");
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        servicesTable.getSelectionModel().clearSelection();
    }

    private void clearForm() {
        nameField.clear();
        descriptionArea.clear();
        priceField.clear();
        durationField.clear();
        categoryCombo.setValue("ТО");
        selectedService = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (nameField.getText().trim().isEmpty()) {
            errors.append("• Название обязательно\n");
        }
        if (priceField.getText().trim().isEmpty()) {
            errors.append("• Цена обязательна\n");
        } else {
            try {
                double p = Double.parseDouble(priceField.getText().trim());
                if (p < 0) errors.append("• Цена не может быть отрицательной\n");
            } catch (NumberFormatException e) {
                errors.append("• Неверный формат цены\n");
            }
        }
        if (durationField.getText().trim().isEmpty()) {
            errors.append("• Продолжительность обязательна\n");
        } else {
            try {
                int d = Integer.parseInt(durationField.getText().trim());
                if (d <= 0) errors.append("• Продолжительность должна быть > 0\n");
            } catch (NumberFormatException e) {
                errors.append("• Продолжительность — только целое число\n");
            }
        }

        if (errors.length() > 0) {
            AlertUtils.showError("Ошибка валидации", "Исправьте следующие поля:", errors.toString(), null);
            return false;
        }
        return true;
    }
}