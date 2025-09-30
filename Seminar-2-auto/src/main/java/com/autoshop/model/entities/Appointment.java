package com.autoshop.model.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Appointment extends Entity {
    public enum Status {
        SCHEDULED("Запланирован"),
        IN_PROGRESS("В работе"),
        COMPLETED("Завершен"),
        CANCELLED("Отменен");

        private final String displayName;

        Status(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private LocalDateTime appointmentDate;
    private Vehicle vehicle;
    private Employee assignedEmployee;
    private List<Service> services;
    private Status status;
    private String notes;
    private double totalPrice;
    private LocalDateTime completedAt;

    public Appointment() {
        super();
        this.services = new ArrayList<>();
        this.status = Status.SCHEDULED;
    }

    public Appointment(int id, LocalDateTime appointmentDate, Vehicle vehicle, Employee assignedEmployee) {
        super(id, "Запись #" + id);
        this.appointmentDate = appointmentDate;
        this.vehicle = vehicle;
        this.assignedEmployee = assignedEmployee;
        this.services = new ArrayList<>();
        this.status = Status.SCHEDULED;
        calculateTotalPrice();
    }

    public LocalDateTime getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(LocalDateTime appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
        calculateTotalPrice();
    }

    public Employee getAssignedEmployee() {
        return assignedEmployee;
    }

    public void setAssignedEmployee(Employee assignedEmployee) {
        this.assignedEmployee = assignedEmployee;
    }

    public List<Service> getServices() {
        return services;
    }

    public void setServices(List<Service> services) {
        this.services = services;
        calculateTotalPrice();
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;

        if (status == Status.COMPLETED) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    // Методы для работы с услугами
    public void addService(Service service) {
        this.services.add(service);
        calculateTotalPrice();
    }

    public void removeService(Service service) {
        this.services.remove(service);
        calculateTotalPrice();
    }

    // Расчет общей стоимости
    private void calculateTotalPrice() {
        this.totalPrice = services.stream()
                .mapToDouble(Service::getPrice)
                .sum();
    }

    // Расчет общего времени
    @JsonIgnore
    public int getTotalDuration() {
        return services.stream()
                .mapToInt(Service::getDuration)
                .sum();
    }
    @JsonIgnore
    public String getFormattedTotalDuration() {
        int totalMinutes = getTotalDuration();
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;

        if (hours > 0) {
            return String.format("%d ч %d мин", hours, minutes);
        } else {
            return String.format("%d мин", minutes);
        }
    }
    @JsonIgnore
    public String getFormattedTotalPrice() {
        return String.format("%,.2f руб.", totalPrice);
    }

    @JsonIgnore
    // Бизнес-методы
    public void markInProgress() {
        setStatus(Status.IN_PROGRESS);
    }

    @JsonIgnore
    public void markCompleted() {
        setStatus(Status.COMPLETED);
    }

    @JsonIgnore
    public void markCancelled() {
        setStatus(Status.CANCELLED);
    }

    @JsonIgnore
    public boolean isScheduled() {
        return status == Status.SCHEDULED;
    }

    @JsonIgnore
    public boolean isInProgress() {
        return status == Status.IN_PROGRESS;
    }

    @JsonIgnore
    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    @JsonIgnore
    public boolean isCancelled() {
        return status == Status.CANCELLED;
    }

    @Override
    public String toString() {
        return String.format("Appointment{id=%d, date=%s, vehicle=%s, employee=%s, status=%s, total=%.2f}",
                getId(), appointmentDate,
                vehicle != null ? vehicle.getLicensePlate() : "null",
                assignedEmployee != null ? assignedEmployee.getFullName() : "null",
                status.getDisplayName(), totalPrice);
    }
}