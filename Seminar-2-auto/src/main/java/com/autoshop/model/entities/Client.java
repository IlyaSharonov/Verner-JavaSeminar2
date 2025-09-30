package com.autoshop.model.entities;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Client extends Entity {
    private String firstName;
    private String lastName;
    private String phone;
    private String email;
    private String address;
    @JsonManagedReference
    private List<Vehicle> vehicles;



    public Client() {
        super();
        this.vehicles = new ArrayList<>();
    }

    public Client(int id, String firstName, String lastName, String phone, String email) {
        super(id, firstName + " " + lastName);
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.vehicles = new ArrayList<>();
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
    }

    public void addVehicle(Vehicle vehicle) {
        this.vehicles.add(vehicle);
    }

    public void removeVehicle(Vehicle vehicle) {
        this.vehicles.remove(vehicle);
    }

    @Override
    public String toString() {
        return String.format("Client{id=%d, name='%s %s', phone='%s', email='%s'}",
                getId(), firstName, lastName, phone, email);
    }
}