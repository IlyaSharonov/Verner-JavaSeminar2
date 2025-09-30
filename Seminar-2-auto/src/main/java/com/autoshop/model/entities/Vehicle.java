package com.autoshop.model.entities;

import java.time.Year;
import com.fasterxml.jackson.annotation.JsonBackReference;

public class Vehicle extends Entity {
    private String licensePlate;
    private String brand;
    private String model;
    private Year year;
    private String vin;
    private String color;
    @JsonBackReference
    private Client owner;




    public Vehicle() {
        super();
    }

    public Vehicle(int id, String licensePlate, String brand, String model, Year year, Client owner) {
        super(id, brand + " " + model);
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.owner = owner;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
        updateName();
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
        updateName();
    }

    public Year getYear() {
        return year;
    }

    public void setYear(Year year) {
        this.year = year;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Client getOwner() {
        return owner;
    }

    public void setOwner(Client owner) {
        this.owner = owner;
    }

    private void updateName() {
        setName(brand + " " + model);
    }

    @Override
    public String toString() {
        return String.format("Vehicle{id=%d, licensePlate='%s', brand='%s', model='%s', year=%s, owner=%s}",
                getId(), licensePlate, brand, model, year, owner != null ? owner.getFullName() : "null");
    }
}