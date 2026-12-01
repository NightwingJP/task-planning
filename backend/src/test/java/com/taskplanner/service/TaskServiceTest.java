package com.taskplanner.service;

import com.taskplanner.exception.TaskNotFoundException;
import com.taskplanner.model.Task;
import com.taskplanner.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias de la lógica de negocio, con el repositorio simulado (Mockito). */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    private Task sampleTask(Long id) {
        Task task = new Task();
        task.setId(id);
        task.setName("Preparar informe");
        task.setDescription("Redactar el informe final del sprint");
        task.setAssignedTo("Maria Gonzalez");
        task.setDueDate(LocalDate.of(2026, 12, 15));
        task.setStatus("POR HACER");
        return task;
    }

    @Test
    void findAll_devuelveTodasLasTareas() {
        when(repository.findAll()).thenReturn(List.of(sampleTask(1L), sampleTask(2L)));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void create_ignoraElIdRecibidoYGuarda() {
        Task incoming = sampleTask(99L);
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task saved = service.create(incoming);

        assertNull(saved.getId(), "el id lo debe generar la base de datos");
        verify(repository).save(incoming);
    }

    @Test
    void update_cambiaLosCamposDeLaTareaExistente() {
        Task existing = sampleTask(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task data = sampleTask(null);
        data.setStatus("HECHO");

        Task updated = service.update(1L, data);

        assertEquals("HECHO", updated.getStatus());
        assertEquals(1L, updated.getId());
    }

    @Test
    void update_lanzaNotFoundSiElIdNoExiste() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.update(404L, sampleTask(null)));
        verify(repository, never()).save(any());
    }

    @Test
    void delete_eliminaSiExiste() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_lanzaNotFoundSiElIdNoExiste() {
        when(repository.existsById(404L)).thenReturn(false);

        assertThrows(TaskNotFoundException.class, () -> service.delete(404L));
        verify(repository, never()).deleteById(any());
    }
}
