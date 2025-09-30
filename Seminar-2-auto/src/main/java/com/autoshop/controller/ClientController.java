package com.autoshop.controller;

import com.autoshop.model.entities.Client;
import com.autoshop.model.manager.AutoShopManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class ClientController implements Initializable {

    @FXML
    private TableView<Client> clientsTable;

    @FXML
    private TableColumn<Client, Integer> idColumn;

    @FXML
    private TableColumn<Client, String> firstNameColumn;

    @FXML
    private TableColumn<Client, String> lastNameColumn;

    @FXML
    private TableColumn<Client, String> phoneColumn;

    @FXML
    private TableColumn<Client, String> emailColumn;

    @FXML
    private TextField searchField;

    @FXML
    private TextField firstNameField;

    @FXML
    private TextField lastNameField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField addressField;

    @FXML
    private Button addButton;

    @FXML
    private Button updateButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button clearButton;

    private AutoShopManager manager;
    private ObservableList<Client> clientsData;
    private Client selectedClient;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        clientsData = FXCollections.observableArrayList();
        clientsTable.setItems(clientsData);

        // Настройка обработчиков событий
        setupEventHandlers();

        // Блокируем кнопки до выбора клиента
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    public void setManager(AutoShopManager manager) {
        this.manager = manager;
        loadClientsData();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
    }

    private void setupEventHandlers() {
        // Обработчик выбора строки в таблице
        clientsTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> onClientSelected(newValue)
        );

        // Обработчик поиска
        searchField.textProperty().addListener((observable, oldValue, newValue) -> searchClients(newValue));
    }

    private void loadClientsData() {
        if (manager != null) {
            clientsData.clear();
            clientsData.addAll(manager.getAllClients());
        }
    }

    private void onClientSelected(Client client) {
        this.selectedClient = client;

        if (client != null) {
            // Заполняем поля формы данными выбранного клиента
            firstNameField.setText(client.getFirstName());
            lastNameField.setText(client.getLastName());
            phoneField.setText(client.getPhone());
            emailField.setText(client.getEmail());
            addressField.setText(client.getAddress());

            // Активируем кнопки редактирования и удаления
            updateButton.setDisable(false);
            deleteButton.setDisable(false);
        } else {
            clearForm();
            updateButton.setDisable(true);
            deleteButton.setDisable(true);
        }
    }

    @FXML
    private void handleAddClient() {
        if (validateForm()) {
            Client client = new Client();
            client.setFirstName(firstNameField.getText().trim());
            client.setLastName(lastNameField.getText().trim());
            client.setPhone(phoneField.getText().trim());
            client.setEmail(emailField.getText().trim());
            client.setAddress(addressField.getText().trim());

            manager.addClient(client);
            loadClientsData();
            clearForm();

            showAlert("Успех", "Клиент успешно добавлен", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void handleUpdateClient() {
        if (selectedClient != null && validateForm()) {
            selectedClient.setFirstName(firstNameField.getText().trim());
            selectedClient.setLastName(lastNameField.getText().trim());
            selectedClient.setPhone(phoneField.getText().trim());
            selectedClient.setEmail(emailField.getText().trim());
            selectedClient.setAddress(addressField.getText().trim());

            manager.updateClient(selectedClient);
            loadClientsData();
            clientsTable.refresh();

            showAlert("Успех", "Данные клиента обновлены", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void handleDeleteClient() {
        if (selectedClient != null) {
            // Подтверждение удаления
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Подтверждение удаления");
            confirmation.setHeaderText("Удаление клиента");
            confirmation.setContentText("Вы уверены, что хотите удалить клиента " +
                    selectedClient.getFullName() + "?");

            if (confirmation.showAndWait().get() == ButtonType.OK) {
                manager.deleteClient(selectedClient.getId());
                loadClientsData();
                clearForm();

                showAlert("Успех", "Клиент удален", Alert.AlertType.INFORMATION);
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        clientsTable.getSelectionModel().clearSelection();
    }

    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        phoneField.clear();
        emailField.clear();
        addressField.clear();
        selectedClient = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    private void searchClients(String query) {
        if (query == null || query.trim().isEmpty()) {
            loadClientsData();
        } else {
            clientsData.clear();
            clientsData.addAll(manager.findClientsByName(query));
        }
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();

        if (firstNameField.getText().trim().isEmpty()) {
            errors.append("• Имя обязательно для заполнения\n");
        }

        if (lastNameField.getText().trim().isEmpty()) {
            errors.append("• Фамилия обязательна для заполнения\n");
        }

        if (phoneField.getText().trim().isEmpty()) {
            errors.append("• Телефон обязателен для заполнения\n");
        }

        if (emailField.getText().trim().isEmpty()) {
            errors.append("• Email обязателен для заполнения\n");
        } else if (!isValidEmail(emailField.getText().trim())) {
            errors.append("• Неверный формат email\n");
        }

        if (errors.length() > 0) {
            showAlert("Ошибка валидации", errors.toString(), Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}