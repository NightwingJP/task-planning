package com.taskplanner.repository;

import com.taskplanner.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Desafío extra (opcional): filtros y búsqueda en el backend
    List<Task> findByStatus(String status);

    List<Task> findByNameContainingIgnoreCase(String name);
}
