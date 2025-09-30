// src/main/java/com/autoshop/controller/AppointmentController.java
package com.autoshop.controller;

import com.autoshop.model.entities.*;
import com.autoshop.model.manager.AutoShopManager;
import com.autoshop.util.AlertUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class AppointmentController implements Initializable {

    @FXML private TableView<Appointment> appointmentsTable;
    @FXML private TableColumn<Appointment, Integer> idColumn;
    @FXML private TableColumn<Appointment, String> dateColumn;
    @FXML private TableColumn<Appointment, String> vehicleColumn;
    @FXML private TableColumn<Appointment, String> employeeColumn;
    @FXML private TableColumn<Appointment, String> statusColumn;
    @FXML private TableColumn<Appointment, String> totalPriceColumn;

    // Форма
    @FXML private ComboBox<Vehicle> vehicleCombo;
    @FXML private ComboBox<Employee> employeeCombo;
    @FXML private ComboBox<Service> serviceCombo;
    @FXML private DatePicker dateDatePicker;
    @FXML private Spinner<Integer> dateHourSpinner;
    @FXML private Spinner<Integer> dateMinuteSpinner;
    @FXML private TextArea notesArea;
    @FXML private Label totalPriceLabel;
    @FXML private Label totalDurationLabel;
    @FXML private Label completionTimeLabel;
    @FXML private ComboBox<Appointment.Status> statusCombo;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;
    @FXML private Button addServiceToAppointmentButton;

    // Список выбранных услуг для текущей записи
    private ObservableList<Service> selectedServices = FXCollections.observableArrayList();
    private ObservableList<Appointment> appointmentsData;
    private Appointment selectedAppointment;
    private AutoShopManager manager;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTableColumns();
        setupDateSpinners();
        setupStatusCombo();
        appointmentsData = FXCollections.observableArrayList();
        appointmentsTable.setItems(appointmentsData);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);

        appointmentsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, appt) -> onAppointmentSelected(appt));
        serviceCombo.setOnAction(e -> onServiceSelected());
        vehicleCombo.setOnAction(e -> onVehicleSelected());
    }

    public void setManager(AutoShopManager manager) {
        this.manager = manager;
        loadAppointmentsData();
        loadVehicles();
        loadServices();
        loadEmployees();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        dateColumn.setCellValueFactory(a -> new javafx.beans.property.SimpleStringProperty(
                a.getValue().getAppointmentDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"))
        ));
        vehicleColumn.setCellValueFactory(a -> new javafx.beans.property.SimpleStringProperty(
                a.getValue().getVehicle() != null ? a.getValue().getVehicle().getLicensePlate() : "—"
        ));
        employeeColumn.setCellValueFactory(a -> new javafx.beans.property.SimpleStringProperty(
                a.getValue().getAssignedEmployee() != null ? a.getValue().getAssignedEmployee().getFullName() : "—"
        ));
        statusColumn.setCellValueFactory(a -> new javafx.beans.property.SimpleStringProperty(
                a.getValue().getStatus().getDisplayName()
        ));
        totalPriceColumn.setCellValueFactory(a -> new javafx.beans.property.SimpleStringProperty(
                a.getValue().getFormattedTotalPrice()
        ));
    }

    private void setupDateSpinners() {
        dateHourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 9));
        dateMinuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));
    }

    private void setupStatusCombo() {
        statusCombo.getItems().addAll(Appointment.Status.values());
        statusCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Appointment.Status status) {
                return status != null ? status.getDisplayName() : "";
            }
            @Override
            public Appointment.Status fromString(String string) {
                return null;
            }
        });
        statusCombo.setValue(Appointment.Status.SCHEDULED);
    }

    private void loadAppointmentsData() {
        if (manager != null) {
            appointmentsData.setAll(manager.getAllAppointments());
        }
    }

    private void loadVehicles() {
        if (manager != null) {
            vehicleCombo.setItems(FXCollections.observableArrayList(manager.getAllVehicles()));
        }
    }

    private void loadServices() {
        if (manager != null) {
            serviceCombo.setItems(FXCollections.observableArrayList(manager.getAllServices()));
        }
    }

    private void loadEmployees() {
        if (manager != null) {
            employeeCombo.setItems(FXCollections.observableArrayList(manager.getAllEmployees()));
        }
    }

    private void onVehicleSelected() {
        // Можно добавить логику: показать только записи по этому автомобилю
    }

    private void onServiceSelected() {
        Service selected = serviceCombo.getValue();
        if (selected != null) {
            // Автоматически подбираем сотрудников, которые могут выполнить эту услугу
            ObservableList<Employee> availableEmployees = FXCollections.observableArrayList(
                    manager.getEmployeesWhoCanProvideService(selected)
            );
            employeeCombo.setItems(availableEmployees);
            if (!availableEmployees.isEmpty()) {
                employeeCombo.setValue(availableEmployees.get(0));
            }

            // Добавляем услугу в список (можно сделать кнопкой "Добавить услугу")
            if (!selectedServices.contains(selected)) {
                selectedServices.add(selected);
                recalculateTotals();
            }
        }
    }

    @FXML
    private void handleAddServiceToAppointment() {
        Service selected = serviceCombo.getValue();
        if (selected != null && !selectedServices.contains(selected)) {
            selectedServices.add(selected);
            recalculateTotals();
        }
    }

    private void recalculateTotals() {
        double total = selectedServices.stream().mapToDouble(Service::getPrice).sum();
        int totalMinutes = selectedServices.stream().mapToInt(Service::getDuration).sum();

        totalPriceLabel.setText(String.format("%.2f руб.", total));
        totalDurationLabel.setText(formatDuration(totalMinutes));

        // Рассчитываем время завершения
        LocalDateTime start = getSelectedDateTime();
        if (start != null) {
            LocalDateTime end = start.plusMinutes(totalMinutes);
            completionTimeLabel.setText(end.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")));
        }
    }

    private String formatDuration(int minutes) {
        int hours = minutes / 60;
        int mins = minutes % 60;
        if (hours > 0) {
            return String.format("%d ч %d мин", hours, mins);
        } else {
            return String.format("%d мин", mins);
        }
    }

    private LocalDateTime getSelectedDateTime() {
        if (dateDatePicker.getValue() != null) {
            int hour = dateHourSpinner.getValue();
            int minute = dateMinuteSpinner.getValue();
            return dateDatePicker.getValue().atTime(hour, minute);
        }
        return null;
    }

    @FXML
    private void handleAddAppointment() {
        LocalDateTime apptDate = getSelectedDateTime();
        Vehicle vehicle = vehicleCombo.getValue();
        Employee employee = employeeCombo.getValue();

        if (apptDate == null || vehicle == null || employee == null || selectedServices.isEmpty()) {
            AlertUtils.showError("Ошибка", "Ошибка валидации", "Заполните все обязательные поля и добавьте хотя бы одну услугу.", null);
            return;
        }

        Appointment appt = new Appointment();
        appt.setAppointmentDate(apptDate);
        appt.setVehicle(vehicle);
        appt.setAssignedEmployee(employee);
        appt.setServices(new java.util.ArrayList<>(selectedServices));
        appt.setStatus(statusCombo.getValue());
        appt.setNotes(notesArea.getText().trim());

        manager.addAppointment(appt);
        loadAppointmentsData();
        clearForm();
        AlertUtils.showInfo("Успех", "Запись успешно создана");
    }

    private void onAppointmentSelected(Appointment appointment) {
        this.selectedAppointment = appointment;
        if (appointment != null) {
            // Заполнение формы
            vehicleCombo.setValue(appointment.getVehicle());
            employeeCombo.setValue(appointment.getAssignedEmployee());
            statusCombo.setValue(appointment.getStatus());
            notesArea.setText(appointment.getNotes());
            selectedServices.setAll(appointment.getServices());
            recalculateTotals();

            // Устанавливаем дату и время
            LocalDateTime date = appointment.getAppointmentDate();
            dateDatePicker.setValue(date.toLocalDate());
            dateHourSpinner.getValueFactory().setValue(date.getHour());
            dateMinuteSpinner.getValueFactory().setValue(date.getMinute());

            updateButton.setDisable(false);
            deleteButton.setDisable(false);
        } else {
            clearForm();
        }
    }

    @FXML
    private void handleUpdateAppointment() {
        if (selectedAppointment != null) {
            LocalDateTime apptDate = getSelectedDateTime();
            if (apptDate == null || vehicleCombo.getValue() == null || employeeCombo.getValue() == null || selectedServices.isEmpty()) {
                AlertUtils.showError("Ошибка", "Ошибка валидации", "Заполните все обязательные поля.", null);
                return;
            }

            selectedAppointment.setAppointmentDate(apptDate);
            selectedAppointment.setVehicle(vehicleCombo.getValue());
            selectedAppointment.setAssignedEmployee(employeeCombo.getValue());
            selectedAppointment.setServices(new java.util.ArrayList<>(selectedServices));
            selectedAppointment.setStatus(statusCombo.getValue());
            selectedAppointment.setNotes(notesArea.getText().trim());

            manager.updateAppointment(selectedAppointment);
            loadAppointmentsData();
            AlertUtils.showInfo("Успех", "Запись обновлена");
        }
    }

    @FXML
    private void handleDeleteAppointment() {
        if (selectedAppointment != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Удаление");
            confirm.setHeaderText("Вы уверены?");
            confirm.setContentText("Запись будет удалена.");
            if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                manager.deleteAppointment(selectedAppointment.getId());
                loadAppointmentsData();
                clearForm();
                AlertUtils.showInfo("Успех", "Запись удалена");
            }
        }
    }

    @FXML
    private void handleClearForm() {
        clearForm();
        appointmentsTable.getSelectionModel().clearSelection();
    }

    private void clearForm() {
        vehicleCombo.setValue(null);
        employeeCombo.setItems(FXCollections.observableArrayList(manager.getAllEmployees()));
        employeeCombo.setValue(null);
        serviceCombo.setValue(null);
        dateDatePicker.setValue(null);
        dateHourSpinner.getValueFactory().setValue(9);
        dateMinuteSpinner.getValueFactory().setValue(0);
        notesArea.clear();
        statusCombo.setValue(Appointment.Status.SCHEDULED);
        selectedServices.clear();
        totalPriceLabel.setText("0.00 руб.");
        totalDurationLabel.setText("0 мин");
        completionTimeLabel.setText("—");
        selectedAppointment = null;
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }
}