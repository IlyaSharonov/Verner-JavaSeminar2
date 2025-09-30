// src/main/java/com/autoshop/controller/DashboardController.java
package com.autoshop.controller;

import com.autoshop.model.entities.Appointment;
import com.autoshop.model.entities.Service;
import com.autoshop.model.manager.AutoShopManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    // Общая статистика
    @FXML private Label totalClientsLabel;
    @FXML private Label totalVehiclesLabel;
    @FXML private Label totalServicesLabel;
    @FXML private Label totalEmployeesLabel;
    @FXML private Label totalAppointmentsLabel;

    // Статусы записей
    @FXML private Label scheduledLabel;
    @FXML private Label inProgressLabel;
    @FXML private Label completedLabel;
    @FXML private Label cancelledLabel;

    // Финансы
    @FXML private Label totalRevenueLabel;
    @FXML private Label averageCheckLabel;
    @FXML private Label todayRevenueLabel;

    // Последние записи
    @FXML private VBox recentAppointmentsBox;

    private AutoShopManager manager;

    public void setManager(AutoShopManager manager) {
        this.manager = manager;
        loadDashboardData();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Пока ничего не делаем — данные загрузятся после setManager()
    }

    private void loadDashboardData() {
        if (manager == null) return;

        Map<String, Object> stats = manager.getStatistics();

        // Общая статистика
        totalClientsLabel.setText(String.valueOf(stats.get("totalClients")));
        totalVehiclesLabel.setText(String.valueOf(stats.get("totalVehicles")));
        totalServicesLabel.setText(String.valueOf(stats.get("totalServices")));
        totalEmployeesLabel.setText(String.valueOf(stats.get("totalEmployees")));
        totalAppointmentsLabel.setText(String.valueOf(stats.get("totalAppointments")));

        // Статусы записей
        @SuppressWarnings("unchecked")
        Map<Appointment.Status, Long> statusMap = (Map<Appointment.Status, Long>) stats.get("appointmentStatus");
        scheduledLabel.setText(String.valueOf(statusMap.getOrDefault(Appointment.Status.SCHEDULED, 0L)));
        inProgressLabel.setText(String.valueOf(statusMap.getOrDefault(Appointment.Status.IN_PROGRESS, 0L)));
        completedLabel.setText(String.valueOf(statusMap.getOrDefault(Appointment.Status.COMPLETED, 0L)));
        cancelledLabel.setText(String.valueOf(statusMap.getOrDefault(Appointment.Status.CANCELLED, 0L)));

        // Финансы
        double totalRevenue = (double) stats.get("totalRevenue");
        totalRevenueLabel.setText(String.format("%.2f руб.", totalRevenue));

        long completedCount = statusMap.getOrDefault(Appointment.Status.COMPLETED, 0L);
        double avgCheck = completedCount > 0 ? totalRevenue / completedCount : 0.0;
        averageCheckLabel.setText(String.format("%.2f руб.", avgCheck));

        // Доход за сегодня
        double todayRevenue = manager.getAppointmentsByDate(LocalDate.now()).stream()
                .filter(Appointment::isCompleted)
                .mapToDouble(Appointment::getTotalPrice)
                .sum();
        todayRevenueLabel.setText(String.format("%.2f руб.", todayRevenue));

        // Последние записи
        loadRecentAppointments();
    }

    private void loadRecentAppointments() {
        recentAppointmentsBox.getChildren().clear();
        List<Appointment> recent = manager.getAllAppointments().stream()
                .sorted((a1, a2) -> a2.getAppointmentDate().compareTo(a1.getAppointmentDate()))
                .limit(5)
                .toList();

        for (Appointment appt : recent) {
            Label apptLabel = new Label(String.format(
                    "%s — %s — %s — %s",
                    appt.getAppointmentDate().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM HH:mm")),
                    appt.getVehicle() != null ? appt.getVehicle().getLicensePlate() : "—",
                    appt.getAssignedEmployee() != null ? appt.getAssignedEmployee().getFullName() : "—",
                    appt.getStatus().getDisplayName()
            ));
            apptLabel.setStyle("-fx-padding: 5px; -fx-border-color: #eee; -fx-border-width: 0 0 1 0;");
            recentAppointmentsBox.getChildren().add(apptLabel);
        }

        if (recent.isEmpty()) {
            recentAppointmentsBox.getChildren().add(new Label("Нет записей"));
        }
    }
}