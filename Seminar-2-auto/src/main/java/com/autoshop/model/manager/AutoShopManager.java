package com.autoshop.model.manager;

import com.autoshop.model.entities.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

public class AutoShopManager {
    private Map<Integer, Client> clients;
    private Map<Integer, Vehicle> vehicles;
    private Map<Integer, Service> services;
    private Map<Integer, Employee> employees;
    private Map<Integer, Appointment> appointments;

    private int nextClientId = 1;
    private int nextVehicleId = 1;
    private int nextServiceId = 1;
    private int nextEmployeeId = 1;
    private int nextAppointmentId = 1;

    public AutoShopManager() {
        this.clients = new HashMap<>();
        this.vehicles = new HashMap<>();
        this.services = new HashMap<>();
        this.employees = new HashMap<>();
        this.appointments = new HashMap<>();
        initializeSampleData();
    }

    // ==================== ИНИЦИАЛИЗАЦИЯ ТЕСТОВЫХ ДАННЫХ ====================
    private void initializeSampleData() {
        // Создаем клиентов
        Client client1 = new Client(nextClientId++, "Иван", "Иванов", "+7-123-456-7890", "ivan@example.com");
        client1.setAddress("ул. Ленина, д. 10, кв. 5");
        Client client2 = new Client(nextClientId++, "Петр", "Петров", "+7-987-654-3210", "petr@example.com");
        client2.setAddress("ул. Пушкина, д. 25, кв. 12");
        Client client3 = new Client(nextClientId++, "Мария", "Сидорова", "+7-111-222-3333", "maria@example.com");

        clients.put(client1.getId(), client1);
        clients.put(client2.getId(), client2);
        clients.put(client3.getId(), client3);

        // Создаем автомобили
        Vehicle vehicle1 = new Vehicle(nextVehicleId++, "А123БВ", "Toyota", "Camry", Year.of(2020), client1);
        vehicle1.setColor("Черный");
        vehicle1.setVin("JTDBT123456789012");

        Vehicle vehicle2 = new Vehicle(nextVehicleId++, "В456ГД", "Honda", "Civic", Year.of(2018), client2);
        vehicle2.setColor("Белый");
        vehicle2.setVin("HONDA987654321098");

        Vehicle vehicle3 = new Vehicle(nextVehicleId++, "Е789ЖЗ", "BMW", "X5", Year.of(2022), client3);
        vehicle3.setColor("Синий");

        vehicles.put(vehicle1.getId(), vehicle1);
        vehicles.put(vehicle2.getId(), vehicle2);
        vehicles.put(vehicle3.getId(), vehicle3);

        client1.addVehicle(vehicle1);
        client2.addVehicle(vehicle2);
        client3.addVehicle(vehicle3);

        // Создаем услуги
        Service service1 = new Service(nextServiceId++, "Замена масла", "Полная замена моторного масла и фильтра", 2500, 60, "ТО");
        Service service2 = new Service(nextServiceId++, "Замена тормозных колодок", "Замена передних и задних тормозных колодок", 5000, 120, "Ремонт");
        Service service3 = new Service(nextServiceId++, "Диагностика двигателя", "Полная диагностика двигателя и систем", 1500, 90, "Диагностика");
        Service service4 = new Service(nextServiceId++, "Замена шин", "Сезонная замена шин с балансировкой", 2000, 45, "ТО");
        Service service5 = new Service(nextServiceId++, "Ремонт подвески", "Диагностика и ремонт элементов подвески", 8000, 180, "Ремонт");

        services.put(service1.getId(), service1);
        services.put(service2.getId(), service2);
        services.put(service3.getId(), service3);
        services.put(service4.getId(), service4);
        services.put(service5.getId(), service5);

        // Создаем сотрудников
        Employee employee1 = new Employee(nextEmployeeId++, "Алексей", "Смирнов", "Механик", "Двигатель, трансмиссия", 50000);
        employee1.setPhone("+7-555-111-2233");
        employee1.setEmail("alexey@autoshop.ru");

        Employee employee2 = new Employee(nextEmployeeId++, "Дмитрий", "Козлов", "Старший механик", "Электрика, диагностика", 70000);
        employee2.setPhone("+7-555-444-5566");
        employee2.setEmail("dmitry@autoshop.ru");

        Employee employee3 = new Employee(nextEmployeeId++, "Ольга", "Новикова", "Администратор", "Прием заказов, клиенты", 40000);
        employee3.setPhone("+7-555-777-8899");
        employee3.setEmail("olga@autoshop.ru");

        employees.put(employee1.getId(), employee1);
        employees.put(employee2.getId(), employee2);
        employees.put(employee3.getId(), employee3);

        // Назначаем услуги сотрудникам
        employee1.addProvidedService(service1);
        employee1.addProvidedService(service2);
        employee1.addProvidedService(service4);

        employee2.addProvidedService(service3);
        employee2.addProvidedService(service5);
        employee2.addProvidedService(service1);

        // Создаем записи
        Appointment appointment1 = new Appointment(nextAppointmentId++,
                LocalDateTime.now().plusDays(1).withHour(10).withMinute(0),
                vehicle1, employee1);
        appointment1.addService(service1);
        appointment1.addService(service3);
        appointment1.setNotes("Клиент просит проверить дополнительно тормозную систему");

        Appointment appointment2 = new Appointment(nextAppointmentId++,
                LocalDateTime.now().plusDays(2).withHour(14).withMinute(30),
                vehicle2, employee2);
        appointment2.addService(service2);
        appointment2.addService(service5);
        appointment2.setStatus(Appointment.Status.SCHEDULED);

        appointments.put(appointment1.getId(), appointment1);
        appointments.put(appointment2.getId(), appointment2);
    }

    // ==================== МЕТОДЫ ДЛЯ КЛИЕНТОВ ====================
    public List<Client> getAllClients() {
        return new ArrayList<>(clients.values());
    }

    public Client getClientById(int id) {
        return clients.get(id);
    }

    public void addClient(Client client) {
        client.setId(nextClientId++);
        clients.put(client.getId(), client);
    }

    public void updateClient(Client client) {
        if (clients.containsKey(client.getId())) {
            clients.put(client.getId(), client);
        }
    }

    public void deleteClient(int id) {
        Client client = clients.remove(id);
        if (client != null) {
            // Удаляем автомобили клиента
            for (Vehicle vehicle : client.getVehicles()) {
                vehicles.remove(vehicle.getId());
            }
            // Удаляем записи связанные с автомобилями клиента
            appointments.values().removeIf(appointment ->
                    appointment.getVehicle() != null &&
                            client.getVehicles().contains(appointment.getVehicle())
            );
        }
    }

    public List<Client> findClientsByName(String name) {
        return clients.values().stream()
                .filter(client -> client.getFullName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    // ==================== МЕТОДЫ ДЛЯ АВТОМОБИЛЕЙ ====================
    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(vehicles.values());
    }

    public Vehicle getVehicleById(int id) {
        return vehicles.get(id);
    }

    public void addVehicle(Vehicle vehicle) {
        vehicle.setId(nextVehicleId++);
        vehicles.put(vehicle.getId(), vehicle);
        if (vehicle.getOwner() != null) {
            vehicle.getOwner().addVehicle(vehicle);
        }
    }

    public void updateVehicle(Vehicle vehicle) {
        if (vehicles.containsKey(vehicle.getId())) {
            vehicles.put(vehicle.getId(), vehicle);
        }
    }

    public void deleteVehicle(int id) {
        Vehicle vehicle = vehicles.remove(id);
        if (vehicle != null && vehicle.getOwner() != null) {
            vehicle.getOwner().removeVehicle(vehicle);
        }
        // Удаляем записи связанные с этим автомобилем
        appointments.values().removeIf(appointment ->
                appointment.getVehicle() != null && appointment.getVehicle().getId() == id
        );
    }

    public List<Vehicle> getVehiclesByClient(Client client) {
        return vehicles.values().stream()
                .filter(vehicle -> vehicle.getOwner() != null && vehicle.getOwner().equals(client))
                .collect(Collectors.toList());
    }

    public List<Vehicle> findVehiclesByLicensePlate(String licensePlate) {
        return vehicles.values().stream()
                .filter(vehicle -> vehicle.getLicensePlate().toLowerCase().contains(licensePlate.toLowerCase()))
                .collect(Collectors.toList());
    }

    // ==================== МЕТОДЫ ДЛЯ УСЛУГ ====================
    public List<Service> getAllServices() {
        return new ArrayList<>(services.values());
    }

    public Service getServiceById(int id) {
        return services.get(id);
    }

    public void addService(Service service) {
        service.setId(nextServiceId++);
        services.put(service.getId(), service);
    }

    public void updateService(Service service) {
        if (services.containsKey(service.getId())) {
            services.put(service.getId(), service);
        }
    }

    public void deleteService(int id) {
        Service service = services.remove(id);
        if (service != null) {
            // Удаляем услугу у сотрудников
            for (Employee employee : employees.values()) {
                employee.removeProvidedService(service);
            }
            // Удаляем услугу из записей
            for (Appointment appointment : appointments.values()) {
                appointment.removeService(service);
            }
        }
    }

    public List<Service> getServicesByCategory(String category) {
        return services.values().stream()
                .filter(service -> service.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    // ==================== МЕТОДЫ ДЛЯ СОТРУДНИКОВ ====================
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }

    public Employee getEmployeeById(int id) {
        return employees.get(id);
    }

    public void addEmployee(Employee employee) {
        employee.setId(nextEmployeeId++);
        employees.put(employee.getId(), employee);
    }

    public void updateEmployee(Employee employee) {
        if (employees.containsKey(employee.getId())) {
            employees.put(employee.getId(), employee);
        }
    }

    public void deleteEmployee(int id) {
        Employee employee = employees.remove(id);
        if (employee != null) {
            // Обнуляем сотрудника в записях
            for (Appointment appointment : appointments.values()) {
                if (appointment.getAssignedEmployee() != null &&
                        appointment.getAssignedEmployee().equals(employee)) {
                    appointment.setAssignedEmployee(null);
                }
            }
        }
    }

    public List<Employee> getEmployeesBySpecialization(String specialization) {
        return employees.values().stream()
                .filter(employee -> employee.getSpecialization().toLowerCase().contains(specialization.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Employee> getEmployeesWhoCanProvideService(Service service) {
        return employees.values().stream()
                .filter(employee -> employee.canProvideService(service))
                .collect(Collectors.toList());
    }

    // ==================== МЕТОДЫ ДЛЯ ЗАПИСЕЙ ====================
    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments.values());
    }

    public Appointment getAppointmentById(int id) {
        return appointments.get(id);
    }

    public void addAppointment(Appointment appointment) {
        appointment.setId(nextAppointmentId++);
        appointments.put(appointment.getId(), appointment);
    }

    public void updateAppointment(Appointment appointment) {
        if (appointments.containsKey(appointment.getId())) {
            appointments.put(appointment.getId(), appointment);
        }
    }

    public void deleteAppointment(int id) {
        appointments.remove(id);
    }

    public List<Appointment> getAppointmentsByStatus(Appointment.Status status) {
        return appointments.values().stream()
                .filter(appointment -> appointment.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointments.values().stream()
                .filter(appointment -> appointment.getAppointmentDate().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByClient(Client client) {
        return appointments.values().stream()
                .filter(appointment -> appointment.getVehicle() != null &&
                        appointment.getVehicle().getOwner() != null &&
                        appointment.getVehicle().getOwner().equals(client))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByEmployee(Employee employee) {
        return appointments.values().stream()
                .filter(appointment -> appointment.getAssignedEmployee() != null &&
                        appointment.getAssignedEmployee().equals(employee))
                .collect(Collectors.toList());
    }

    // ==================== СТАТИСТИКА ====================
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalClients", clients.size());
        stats.put("totalVehicles", vehicles.size());
        stats.put("totalServices", services.size());
        stats.put("totalEmployees", employees.size());
        stats.put("totalAppointments", appointments.size());

        // Статистика по статусам записей
        Map<Appointment.Status, Long> appointmentStats = appointments.values().stream()
                .collect(Collectors.groupingBy(Appointment::getStatus, Collectors.counting()));
        stats.put("appointmentStatus", appointmentStats);

        // Общий доход
        double totalRevenue = appointments.values().stream()
                .filter(appointment -> appointment.isCompleted())
                .mapToDouble(Appointment::getTotalPrice)
                .sum();
        stats.put("totalRevenue", totalRevenue);

        return stats;
    }

    // ==================== ПОИСК ====================
    public List<Object> search(String query) {
        List<Object> results = new ArrayList<>();

        // Поиск клиентов
        results.addAll(findClientsByName(query));

        // Поиск автомобилей по номеру
        results.addAll(findVehiclesByLicensePlate(query));

        // Поиск услуг
        results.addAll(services.values().stream()
                .filter(service -> service.getName().toLowerCase().contains(query.toLowerCase()) ||
                        service.getDescription().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList()));

        // Поиск сотрудников
        results.addAll(employees.values().stream()
                .filter(employee -> employee.getFullName().toLowerCase().contains(query.toLowerCase()) ||
                        employee.getPosition().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList()));

        return results;
    }
}