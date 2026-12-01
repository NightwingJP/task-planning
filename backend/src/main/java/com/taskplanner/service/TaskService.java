package com.taskplanner.service;

import com.taskplanner.exception.TaskNotFoundException;
import com.taskplanner.model.Task;
import com.taskplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Task> findByStatus(String status) {
        return repository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<Task> searchByName(String name) {
        return repository.findByNameContainingIgnoreCase(name);
    }

    @Transactional
    public Task create(Task task) {
        task.setId(null); // el id lo genera la base de datos
        return repository.save(task);
    }

    @Transactional
    public Task update(Long id, Task data) {
        Task existing = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        existing.setName(data.getName());
        existing.setDescription(data.getDescription());
        existing.setAssignedTo(data.getAssignedTo());
        existing.setDueDate(data.getDueDate());
        existing.setStatus(data.getStatus());
        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
