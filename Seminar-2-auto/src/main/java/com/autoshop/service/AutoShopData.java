// src/main/java/com/autoshop/service/AutoShopData.java
package com.autoshop.service;

import com.autoshop.model.entities.*;
import java.time.LocalDateTime;
import java.util.List;

public class AutoShopData {
    private LocalDateTime exportDate;
    private int totalRecords;
    private List<Client> clients;
    private List<Vehicle> vehicles;
    private List<Service> services;
    private List<Employee> employees;
    private List<Appointment> appointments;

    // Геттеры и сеттеры
    public LocalDateTime getExportDate() { return exportDate; }
    public void setExportDate(LocalDateTime exportDate) { this.exportDate = exportDate; }

    public int getTotalRecords() { return totalRecords; }
    public void setTotalRecords(int totalRecords) { this.totalRecords = totalRecords; }

    public List<Client> getClients() { return clients; }
    public void setClients(List<Client> clients) { this.clients = clients; }

    public List<Vehicle> getVehicles() { return vehicles; }
    public void setVehicles(List<Vehicle> vehicles) { this.vehicles = vehicles; }

    public List<Service> getServices() { return services; }
    public void setServices(List<Service> services) { this.services = services; }

    public List<Employee> getEmployees() { return employees; }
    public void setEmployees(List<Employee> employees) { this.employees = employees; }

    public List<Appointment> getAppointments() { return appointments; }
    public void setAppointments(List<Appointment> appointments) { this.appointments = appointments; }
}