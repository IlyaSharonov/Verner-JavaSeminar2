// src/main/java/com/autoshop/service/JSONManager.java
package com.autoshop.service;

import com.autoshop.model.entities.*;
import com.autoshop.model.manager.AutoShopManager;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class JSONManager {

    private final ObjectMapper objectMapper;

    public JSONManager() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    // === СОХРАНЕНИЕ ===
    public void saveToJSON(AutoShopManager manager, String filename) throws IOException {
        AutoShopData data = new AutoShopData();
        data.setExportDate(java.time.LocalDateTime.now());
        data.setTotalRecords(
                manager.getAllClients().size() +
                        manager.getAllVehicles().size() +
                        manager.getAllServices().size() +
                        manager.getAllEmployees().size() +
                        manager.getAllAppointments().size()
        );
        data.setClients(manager.getAllClients());
        data.setVehicles(manager.getAllVehicles());
        data.setServices(manager.getAllServices());
        data.setEmployees(manager.getAllEmployees());
        data.setAppointments(manager.getAllAppointments());

        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filename), data);
    }

    // === ЗАГРУЗКА ===
    public AutoShopManager loadFromJSON(String filename) throws IOException {
        AutoShopData data = objectMapper.readValue(new File(filename), AutoShopData.class);

        AutoShopManager manager = new AutoShopManager();
        clearManager(manager);

        // 1. Клиенты
        Map<Integer, Client> clientMap = new HashMap<>();
        for (Client c : data.getClients()) {
            manager.addClient(c);
            clientMap.put(c.getId(), c);
        }

        // 2. Услуги
        Map<Integer, Service> serviceMap = new HashMap<>();
        for (Service s : data.getServices()) {
            manager.addService(s);
            serviceMap.put(s.getId(), s);
        }

        // 3. Сотрудники
        Map<Integer, Employee> employeeMap = new HashMap<>();
        for (Employee e : data.getEmployees()) {
            // Восстанавливаем услуги
            List<Service> actualServices = new ArrayList<>();
            for (Service s : e.getProvidedServices()) {
                Service real = serviceMap.get(s.getId());
                if (real != null) actualServices.add(real);
            }
            e.setProvidedServices(actualServices);
            manager.addEmployee(e);
            employeeMap.put(e.getId(), e);
        }

        // 4. Автомобили
        Map<Integer, Vehicle> vehicleMap = new HashMap<>();
        for (Vehicle v : data.getVehicles()) {
            if (v.getOwner() != null) {
                Client owner = clientMap.get(v.getOwner().getId());
                v.setOwner(owner);
                if (owner != null) owner.addVehicle(v);
            }
            manager.addVehicle(v);
            vehicleMap.put(v.getId(), v);
        }

        // 5. Записи
        for (Appointment a : data.getAppointments()) {
            if (a.getVehicle() != null) {
                a.setVehicle(vehicleMap.get(a.getVehicle().getId()));
            }
            if (a.getAssignedEmployee() != null) {
                a.setAssignedEmployee(employeeMap.get(a.getAssignedEmployee().getId()));
            }
            List<Service> actualServices = new ArrayList<>();
            for (Service s : a.getServices()) {
                Service real = serviceMap.get(s.getId());
                if (real != null) actualServices.add(real);
            }
            a.setServices(actualServices);
            manager.addAppointment(a);
        }

        return manager;
    }

    private void clearManager(AutoShopManager manager) {
        new ArrayList<>(manager.getAllAppointments()).forEach(a -> manager.deleteAppointment(a.getId()));
        new ArrayList<>(manager.getAllEmployees()).forEach(e -> manager.deleteEmployee(e.getId()));
        new ArrayList<>(manager.getAllServices()).forEach(s -> manager.deleteService(s.getId()));
        new ArrayList<>(manager.getAllVehicles()).forEach(v -> manager.deleteVehicle(v.getId()));
        new ArrayList<>(manager.getAllClients()).forEach(c -> manager.deleteClient(c.getId()));
    }
}