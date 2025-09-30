package com.autoshop.model.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Employee extends Entity {
    private String firstName;
    private String lastName;
    private String position; // Должность
    private String specialization; // Специализация
    private String phone;
    private String email;
    private double salary;
    private LocalDate hireDate;
    private boolean isActive;
    private List<Service> providedServices; // Услуги, которые может выполнять сотрудник

    public Employee() {
        super();
        this.providedServices = new ArrayList<>();
        this.isActive = true;
    }

    public Employee(int id, String firstName, String lastName, String position, String specialization, double salary) {
        super(id, firstName + " " + lastName);
        this.firstName = firstName;
        this.lastName = lastName;
        this.position = position;
        this.specialization = specialization;
        this.salary = salary;
        this.hireDate = LocalDate.now();
        this.providedServices = new ArrayList<>();
        this.isActive = true;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        updateFullName();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
        updateFullName();
    }
@JsonIgnore
    public String getFullName() {
        return firstName + " " + lastName;
    }

    private void updateFullName() {
        setName(getFullName());
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public List<Service> getProvidedServices() {
        return providedServices;
    }

    public void setProvidedServices(List<Service> providedServices) {
        this.providedServices = providedServices;
    }

    public void addProvidedService(Service service) {
        this.providedServices.add(service);
    }

    public void removeProvidedService(Service service) {
        this.providedServices.remove(service);
    }

    public boolean canProvideService(Service service) {
        return providedServices.contains(service);
    }

    // Форматированная зарплата
    @JsonIgnore
    public String getFormattedSalary() {
        return String.format("%,.2f руб.", salary);
    }

    @Override
    public String toString() {
        return String.format("Employee{id=%d, name='%s %s', position='%s', specialization='%s', salary=%.2f}",
                getId(), firstName, lastName, position, specialization, salary);
    }
}