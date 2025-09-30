package com.autoshop.model.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Service extends Entity {
    private String description;
    private double price;
    private int duration; // в минутах
    private String category; // ТО, ремонт, диагностика и т.д.

    public Service() {
        super();
    }

    public Service(int id, String name, String description, double price, int duration, String category) {
        super(id, name);
        this.description = description;
        this.price = price;
        this.duration = duration;
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    // Форматированная продолжительность
    @JsonIgnore
    public String getFormattedDuration() {
        int hours = duration / 60;
        int minutes = duration % 60;

        if (hours > 0) {
            return String.format("%d ч %d мин", hours, minutes);
        } else {
            return String.format("%d мин", minutes);
        }
    }

    // Форматированная цена
    @JsonIgnore
    public String getFormattedPrice() {
        return String.format("%,.2f руб.", price);
    }

    @Override
    public String toString() {
        return String.format("Service{id=%d, name='%s', price=%.2f, duration=%d, category='%s'}",
                getId(), getName(), price, duration, category);
    }
}