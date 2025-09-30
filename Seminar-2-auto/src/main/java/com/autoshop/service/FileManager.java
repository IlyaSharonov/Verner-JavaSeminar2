package com.autoshop.service;

import com.autoshop.model.entities.*;
import com.autoshop.model.manager.AutoShopManager;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.HashMap;
import java.util.Map;

public class FileManager {

    public void saveToFile(AutoShopManager manager, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {

            // Сохраняем клиентов
            writer.println("=== CLIENTS ===");
            for (Client client : manager.getAllClients()) {
                writer.println(String.format("CLIENT|%d|%s|%s|%s|%s|%s|%s|%s",
                        client.getId(),
                        escape(client.getFirstName()),
                        escape(client.getLastName()),
                        escape(client.getPhone()),
                        escape(client.getEmail()),
                        escape(client.getAddress()),
                        client.getCreatedAt(),
                        client.getUpdatedAt()
                ));
            }

            // Сохраняем автомобили
            writer.println("=== VEHICLES ===");
            for (Vehicle vehicle : manager.getAllVehicles()) {
                writer.println(String.format("VEHICLE|%d|%s|%s|%s|%s|%s|%s|%s|%d|%s|%s",
                        vehicle.getId(),
                        escape(vehicle.getLicensePlate()),
                        escape(vehicle.getBrand()),
                        escape(vehicle.getModel()),
                        vehicle.getYear(),
                        escape(vehicle.getVin()),
                        escape(vehicle.getColor()),
                        vehicle.getCreatedAt(),
                        vehicle.getOwner() != null ? vehicle.getOwner().getId() : 0,
                        vehicle.getCreatedAt(),
                        vehicle.getUpdatedAt()
                ));
            }

            // Сохраняем услуги
            writer.println("=== SERVICES ===");
            for (Service service : manager.getAllServices()) {
                writer.println(String.format("SERVICE|%d|%s|%s|%.2f|%d|%s|%s|%s",
                        service.getId(),
                        escape(service.getName()),
                        escape(service.getDescription()),
                        service.getPrice(),
                        service.getDuration(),
                        escape(service.getCategory()),
                        service.getCreatedAt(),
                        service.getUpdatedAt()
                ));
            }

            // Сохраняем сотрудников
            writer.println("=== EMPLOYEES ===");
            for (Employee employee : manager.getAllEmployees()) {
                writer.println(String.format("EMPLOYEE|%d|%s|%s|%s|%s|%s|%s|%.2f|%s|%s|%s|%s",
                        employee.getId(),
                        escape(employee.getFirstName()),
                        escape(employee.getLastName()),
                        escape(employee.getPosition()),
                        escape(employee.getSpecialization()),
                        escape(employee.getPhone()),
                        escape(employee.getEmail()),
                        employee.getSalary(),
                        employee.getHireDate(),
                        employee.isActive(),
                        employee.getCreatedAt(),
                        employee.getUpdatedAt()
                ));
            }

            // Сохраняем записи
            writer.println("=== APPOINTMENTS ===");
            for (Appointment appointment : manager.getAllAppointments()) {
                StringBuilder sb = new StringBuilder();
                sb.append(String.format("APPOINTMENT|%d|%s|%d|%d|%s|%s|%.2f|%s",
                        appointment.getId(),
                        appointment.getAppointmentDate(),
                        appointment.getVehicle() != null ? appointment.getVehicle().getId() : 0,
                        appointment.getAssignedEmployee() != null ? appointment.getAssignedEmployee().getId() : 0,
                        appointment.getStatus().name(),
                        escape(appointment.getNotes()),
                        appointment.getTotalPrice(),
                        appointment.getCreatedAt()
                ));

                // Добавляем ID услуг
                for (Service service : appointment.getServices()) {
                    sb.append("|").append(service.getId());
                }

                writer.println(sb.toString());
            }

            // Сохраняем связи сотрудников и услуг
            writer.println("=== EMPLOYEE_SERVICES ===");
            for (Employee employee : manager.getAllEmployees()) {
                for (Service service : employee.getProvidedServices()) {
                    writer.println(String.format("EMP_SERVICE|%d|%d",
                            employee.getId(),
                            service.getId()
                    ));
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка сохранения в файл: " + e.getMessage(), e);
        }
    }

    public AutoShopManager loadFromFile(String filename) {
        AutoShopManager manager = new AutoShopManager();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            String section = "";
            Map<Integer, Client> clientMap = new HashMap<>();
            Map<Integer, Vehicle> vehicleMap = new HashMap<>();
            Map<Integer, Service> serviceMap = new HashMap<>();
            Map<Integer, Employee> employeeMap = new HashMap<>();

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Определяем раздел
                if (line.startsWith("===")) {
                    section = line;
                    continue;
                }

                String[] parts = line.split("\\|", -1); // -1 чтобы сохранить пустые строки

                try {
                    switch (section) {
                        case "=== CLIENTS ===":
                            if (parts[0].equals("CLIENT") && parts.length >= 8) {
                                Client client = new Client();
                                client.setId(Integer.parseInt(parts[1]));
                                client.setFirstName(unescape(parts[2]));
                                client.setLastName(unescape(parts[3]));
                                client.setPhone(unescape(parts[4]));
                                client.setEmail(unescape(parts[5]));
                                client.setAddress(unescape(parts[6]));

                                manager.addClient(client);
                                clientMap.put(client.getId(), client);
                            }
                            break;

                        case "=== VEHICLES ===":
                            if (parts[0].equals("VEHICLE") && parts.length >= 9) {
                                Vehicle vehicle = new Vehicle();
                                vehicle.setId(Integer.parseInt(parts[1]));
                                vehicle.setLicensePlate(unescape(parts[2]));
                                vehicle.setBrand(unescape(parts[3]));
                                vehicle.setModel(unescape(parts[4]));
                                vehicle.setYear(Year.parse(parts[5]));
                                vehicle.setVin(unescape(parts[6]));
                                vehicle.setColor(unescape(parts[7]));

                                int ownerId = Integer.parseInt(parts[8]);
                                if (ownerId > 0) {
                                    vehicle.setOwner(clientMap.get(ownerId));
                                }

                                manager.addVehicle(vehicle);
                                vehicleMap.put(vehicle.getId(), vehicle);
                            }
                            break;

                        case "=== SERVICES ===":
                            if (parts[0].equals("SERVICE") && parts.length >= 8) {
                                Service service = new Service();
                                service.setId(Integer.parseInt(parts[1]));
                                service.setName(unescape(parts[2]));
                                service.setDescription(unescape(parts[3]));
                                service.setPrice(Double.parseDouble(parts[4]));
                                service.setDuration(Integer.parseInt(parts[5]));
                                service.setCategory(unescape(parts[6]));

                                manager.addService(service);
                                serviceMap.put(service.getId(), service);
                            }
                            break;

                        case "=== EMPLOYEES ===":
                            if (parts[0].equals("EMPLOYEE") && parts.length >= 12) {
                                Employee employee = new Employee();
                                employee.setId(Integer.parseInt(parts[1]));
                                employee.setFirstName(unescape(parts[2]));
                                employee.setLastName(unescape(parts[3]));
                                employee.setPosition(unescape(parts[4]));
                                employee.setSpecialization(unescape(parts[5]));
                                employee.setPhone(unescape(parts[6]));
                                employee.setEmail(unescape(parts[7]));
                                employee.setSalary(Double.parseDouble(parts[8]));
                                employee.setHireDate(LocalDate.parse(parts[9]));
                                employee.setActive(Boolean.parseBoolean(parts[10]));

                                manager.addEmployee(employee);
                                employeeMap.put(employee.getId(), employee);
                            }
                            break;

                        case "=== APPOINTMENTS ===":
                            if (parts[0].equals("APPOINTMENT") && parts.length >= 9) {
                                Appointment appointment = new Appointment();
                                appointment.setId(Integer.parseInt(parts[1]));
                                appointment.setAppointmentDate(LocalDateTime.parse(parts[2]));

                                int vehicleId = Integer.parseInt(parts[3]);
                                if (vehicleId > 0) {
                                    appointment.setVehicle(vehicleMap.get(vehicleId));
                                }

                                int employeeId = Integer.parseInt(parts[4]);
                                if (employeeId > 0) {
                                    appointment.setAssignedEmployee(employeeMap.get(employeeId));
                                }

                                appointment.setStatus(Appointment.Status.valueOf(parts[5]));
                                appointment.setNotes(unescape(parts[6]));

                                // Добавляем услуги (начиная с 8 элемента)
                                for (int i = 8; i < parts.length; i++) {
                                    if (!parts[i].isEmpty()) {
                                        int serviceId = Integer.parseInt(parts[i]);
                                        Service service = serviceMap.get(serviceId);
                                        if (service != null) {
                                            appointment.addService(service);
                                        }
                                    }
                                }

                                manager.addAppointment(appointment);
                            }
                            break;

                        case "=== EMPLOYEE_SERVICES ===":
                            if (parts[0].equals("EMP_SERVICE") && parts.length >= 3) {
                                int employeeId = Integer.parseInt(parts[1]);
                                int serviceId = Integer.parseInt(parts[2]);

                                Employee employee = employeeMap.get(employeeId);
                                Service service = serviceMap.get(serviceId);

                                if (employee != null && service != null) {
                                    employee.addProvidedService(service);
                                }
                            }
                            break;
                    }
                } catch (Exception e) {
                    System.err.println("Ошибка обработки строки: " + line);
                    e.printStackTrace();
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("Ошибка загрузки из файла: " + e.getMessage(), e);
        }

        return manager;
    }

    public boolean isValidFileFormat(String filename) {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean hasClientsSection = false;
            boolean hasValidData = false;

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("=== CLIENTS ===")) {
                    hasClientsSection = true;
                }
                if (line.startsWith("CLIENT|") || line.startsWith("VEHICLE|") ||
                        line.startsWith("SERVICE|") || line.startsWith("EMPLOYEE|")) {
                    hasValidData = true;
                }
            }

            return hasClientsSection && hasValidData;

        } catch (IOException e) {
            return false;
        }
    }

    private String escape(String str) {
        if (str == null) return "";
        return str.replace("|", "\\|").replace("\n", "\\n");
    }

    private String unescape(String str) {
        if (str == null) return "";
        return str.replace("\\|", "|").replace("\\n", "\n");
    }
}