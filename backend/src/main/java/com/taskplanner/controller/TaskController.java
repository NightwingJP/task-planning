package com.taskplanner.controller;

import com.taskplanner.model.Task;
import com.taskplanner.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints bajo /api/tasks.
 *
 * CORS: se configura de forma global en config/CorsConfig.java.
 */
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // GET /api/tasks            -> todas
    // GET /api/tasks?status=X   -> filtradas por estado (desafío extra)
    // GET /api/tasks?name=X     -> búsqueda por nombre (desafío extra)
    @GetMapping
    public List<Task> getAll(@RequestParam(required = false) String status,
                             @RequestParam(required = false) String name) {
        if (status != null && !status.isBlank()) {
            return service.findByStatus(status);
        }
        if (name != null && !name.isBlank()) {
            return service.searchByName(name);
        }
        return service.findAll();
    }

    // POST /api/tasks -> 201 Created
    @PostMapping
    public ResponseEntity<Task> create(@Valid @RequestBody Task task) {
        Task saved = service.create(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // PUT /api/tasks/{id} -> 200 OK, o 404 si no existe
    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @Valid @RequestBody Task task) {
        return service.update(id, task);
    }

    // DELETE /api/tasks/{id} -> 204 No Content, o 404 si no existe
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
