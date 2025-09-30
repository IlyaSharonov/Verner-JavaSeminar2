package com.autoshop.model.entities;

import com.autoshop.model.interfaces.Identifiable;
import com.autoshop.model.interfaces.FileOperations;
import com.autoshop.model.interfaces.JSONOperations;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

public abstract class Entity implements Identifiable, FileOperations, JSONOperations {
    protected int id;
    protected String name;
    protected LocalDateTime createdAt;
    protected LocalDateTime updatedAt;

    public Entity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Entity(int id, String name) {
        this();
        this.id = id;
        this.name = name;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Базовые реализации методов интерфейсов (можно переопределить в дочерних классах)
    @JsonIgnore
    @Override
    public void saveToFile(String filename) {
        // Базовая реализация - будет переопределена в сервисах
    }

    @JsonIgnore
    @Override
    public void loadFromFile(String filename) {
        // Базовая реализация - будет переопределена в сервисах
    }

    @JsonIgnore
    @Override
    public void saveToJSON(String filename) {
        // Базовая реализация - будет переопределена в сервисах
    }

    @JsonIgnore
    @Override
    public void loadFromJSON(String filename) {
        // Базовая реализация - будет переопределена в сервисах
    }

    @Override
    public String toString() {
        return String.format("%s{id=%d, name='%s'}",
                this.getClass().getSimpleName(), id, name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Entity entity = (Entity) o;
        return id == entity.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}