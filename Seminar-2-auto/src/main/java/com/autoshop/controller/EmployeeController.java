// src/main/java/com/autoshop/controller/EmployeeController.java
package com.autoshop.controller;

import com.autoshop.model.entities.Employee;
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
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class EmployeeController implements Initializable {

    @FXML private TableView<Employee> employeesTable;
    @FXML private TableColumn<Employee, Integer> idColumn;
    @FXML private TableColumn<Employee, String> fullNameColumn;
    @FXML private TableColumn<Employee, String> positionColumn;
    @FXML private TableColumn<Employee, String> specializationColumn;
    @FXML private TableColumn<Employee, String> phoneColumn;
    @FXML private TableColumn<Employee, String> salaryColumn;

    @FXML private TextField searchField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField positionField;
    @FXML private TextField specializationField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField salaryField;
    @FXML private DatePicker hireDatePicker;
    @FXML private CheckBox activeCheckBox;
    @FXML private ListView<Service> allServicesListView;
    @FXML private ListView<Service> assignedServicesListView;
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;
    @FXML private Button assignServiceButton;
    @FXML private Button removeServiceButton;

    private AutoShopManager manager;
    private ObservableList<Employee> employeesData;
    private ObservableList<Service> allServices;
    private ObservableList<Service> assignedServices;
    private Employee selectedEmployee;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupServiceLists();
        employeesData = FXCollections.observableArrayList();
        employeesTable.setItems(employeesData);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        assignServiceButton.setDisable(true);
        removeServiceButton.setDisable(true);

        employeesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, emp) -> onEmployeeSelected(emp));
        searchField.textProperty().addListener((obs, old, query) -> searchEmployees(query));
    }

    public void setManager(AutoShopManager manager) {
        this.manager = manager;
        loadEmployeesData();
        loadAllServices();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        fullNameColumn.setCellValueFactory(emp -> new javafx.beans.property.SimpleStringProperty(emp.getValue().getFullName()));
        positionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
        specializationColumn.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        salaryColumn.setCellValueFactory(emp -> new javafx.beans.property.SimpleStringProperty(emp.getValue().getFormattedSalary()));
    }

    private void setupServiceLists() {
        allServices = FXCollections.observableArrayList();
        assignedServices = FXCollections.observableArrayList();
        allServicesListView.setItems(allServices);
        assignedServicesListView.setItems(assignedServices);

        allServicesListView.getSelectionModel().selectedItemProperty().addListener((obs, old, svc) -> {
            assignServiceButton.setDisable(svc == null || assignedServices.contains(svc));
        });

        assignedServicesListView.getSelectionModel().selectedItemProperty().addListener((obs, old, svc) -> {
            removeServiceButton.setDisable(svc == null);
        });
    }

    private void loadEmployeesData() {
        if (manager != null) {
            employeesData.setAll(manager.getAllEmployees());
        }
    }

    private void loadAllServices() {
        if (manager != null) {
            allServices.setAll(manager.getAllServices());
        }
    }

    private void onEmployeeSelected(Employee employee) {
        this.selectedEmployee = employee;
        if (employee != null) {
            firstNameField.setText(employee.getFirstName());
            lastNameField.setText(employee.getLastName());
            positionField.setText(employee.getPosition());
            specializationField.setText(employee.getSpecialization());
            phoneField.setText(employee.getPhone());
            emailField.setText(employee.getEmail());
            salaryField.setText(String.valueOf(employee.getSalary()));
            hireDatePicker.setValue(employee.getHireDate());
            activeCheckBox.setSelected(employee.isActive());
            assignedServices.setAll(employee.getProvidedServices());
            updateButton.setDisable(false);
            deleteButton.setDisable(false);
            assignServiceButton.setDisable(false);
            removeServiceButton.setDisable(false);
        } else {
            clearForm();
        }
    }

    @FXML
    private void handleAddEmployee() {
        if (validateForm()) {
            Employee emp = new Employee();
            emp.setFirstName(firstNameField.getText().trim());
            emp.setLastName(lastNameField.getText().trim());
            emp.setPosition(positionField.getText().trim());
            emp.setSpecialization(specializationField.getText().trim());
            emp.setPhone(phoneField.getText().trim());
            emp.setEmail(emailField.getText().trim());
            emp.setSalary(Double.parseDouble(salaryField.getText().trim()));
            emp.setHireDate(hireDatePicker.getValue() != null ? hireDatePicker.getValue() : LocalDate.now());
            emp.setActive(activeCheckBox.isSelected());
            emp.setProvidedServices(new java.util.ArrayList<>(assignedServices));

            manager.addEmployee(emp);
            loadEmployeesData();
            clearForm();
            AlertUtils.showInfo("Успех", "Сотрудник добавлен");
        }
    }

    @FXML
    private void handleUpdateEmployee() {
        if (selectedEmployee != null && validateForm()) {
            selectedEmployee.setFirstName(firstNameField.getText().trim());
            selectedEmployee.setLastName(lastNameField.getText().trim());
            selectedEmployee.setPosition(positionField.getText().trim());
            selectedEmployee.setSpecialization(specializationField.getText().trim());
            selectedEmployee.setPhone(phoneField.getText().trim());
            selectedEmployee.setEmail(emailField.getText().trim());
            selectedEmployee.setSalary(Double.parseDouble(salaryField.getText().trim()));
            selectedEmployee.setHireDate(hireDatePicker.getValue() != null ? hireDatePicker.getValue() : LocalDate.now());
            selectedEmployee.setActive(activeCheckBox.isSelected());
            selectedEmployee.setProvidedServices(new java.util.ArrayList<>(assignedServices));

            manager.updateEmployee(selectedEmployee);
            loadEmployeesData();
            AlertUtils.showInfo("Успех", "Сотрудник обновлён");
        }
    }

    @FXML
    private void handleDeleteEmployee() {
        if (selectedEmployee != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Удаление");
            confirm.setHeaderText("Вы уверены?");
            confirm.setContentText("Сотрудник \"" + selectedEmployee.getFullName() + "\" будет удалён.");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                manager.deleteEmployee(selectedEmployee.getId());
                loadEmployeesData();
                clearForm();
                AlertUtils.showInfo("Успех", "Сотрудник удалён");
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        employeesTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void handleAssignService() {
        Service selected = allServicesListView.getSelectionModel().getSelectedItem();
        if (selected != null && !assignedServices.contains(selected)) {
            assignedServices.add(selected);
        }
    }

    @FXML
    private void handleRemoveService() {
        Service selected = assignedServicesListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            assignedServices.remove(selected);
        }
    }

    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        positionField.clear();
        specializationField.clear();
        phoneField.clear();
        emailField.clear();
        salaryField.clear();
        hireDatePicker.setValue(null);
        activeCheckBox.setSelected(true);
        assignedServices.clear();
        selectedEmployee = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        assignServiceButton.setDisable(true);
        removeServiceButton.setDisable(true);
    }

    private void searchEmployees(String query) {
        if (query == null || query.trim().isEmpty()) {
            loadEmployeesData();
        } else {
            employeesData.setAll(manager.getAllEmployees().stream()
                    .filter(e -> e.getFullName().toLowerCase().contains(query.toLowerCase()) ||
                            e.getPosition().toLowerCase().contains(query.toLowerCase()))
                    .collect(Collectors.toList()));
        }
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        if (firstNameField.getText().trim().isEmpty()) errors.append("• Имя обязательно\n");
        if (lastNameField.getText().trim().isEmpty()) errors.append("• Фамилия обязательна\n");
        if (salaryField.getText().trim().isEmpty()) {
            errors.append("• Зарплата обязательна\n");
        } else {
            try {
                double s = Double.parseDouble(salaryField.getText().trim());
                if (s < 0) errors.append("• Зарплата не может быть отрицательной\n");
            } catch (NumberFormatException e) {
                errors.append("• Неверный формат зарплаты\n");
            }
        }
        if (errors.length() > 0) {
            AlertUtils.showError("Ошибка валидации", "Исправьте поля:", errors.toString(), null);
            return false;
        }
        return true;
    }
}