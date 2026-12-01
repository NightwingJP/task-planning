package com.taskplanner.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Entidad Task. Las mismas reglas que validaba el frontend en el Sprint 2
 * (nombre y asignado > 8 caracteres, descripción > 15) se aplican ahora también
 * en el servidor, que es la validación que realmente protege los datos.
 */
@Entity
@Table(name = "tasks")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre no puede estar en blanco")
    @Size(min = 9, max = 100, message = "El nombre debe tener entre 9 y 100 caracteres")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "La descripción no puede estar en blanco")
    @Size(min = 16, max = 500, message = "La descripción debe tener entre 16 y 500 caracteres")
    @Column(nullable = false, length = 500)
    private String description;

    @NotBlank(message = "El campo 'asignado a' no puede estar en blanco")
    @Size(min = 9, max = 100, message = "El campo 'asignado a' debe tener entre 9 y 100 caracteres")
    @Column(name = "assigned_to", nullable = false, length = 100)
    private String assignedTo;

    @NotNull(message = "La fecha de entrega es obligatoria")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @NotBlank(message = "El estado es obligatorio")
    @Column(nullable = false, length = 20)
    private String status;

    public Task() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
