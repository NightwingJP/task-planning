package com.taskplanner.controller;

import com.taskplanner.exception.TaskNotFoundException;
import com.taskplanner.model.Task;
import com.taskplanner.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas de la capa web con MockMvc: códigos HTTP y formato JSON, con el servicio simulado. */
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    private static final String VALID_JSON = """
            {
              "name": "Preparar informe",
              "description": "Redactar el informe final del sprint",
              "assignedTo": "Maria Gonzalez",
              "dueDate": "2026-12-15",
              "status": "POR HACER"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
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
    void getAll_devuelve200ConLaLista() throws Exception {
        when(service.findAll()).thenReturn(List.of(sampleTask(1L)));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Preparar informe"))
                .andExpect(jsonPath("$[0].dueDate").value("2026-12-15"));
    }

    @Test
    void post_conDatosValidos_devuelve201() throws Exception {
        when(service.create(any(Task.class))).thenReturn(sampleTask(1L));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void post_conCuerpoVacio_devuelve400ConErroresPorCampo() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.description").exists())
                .andExpect(jsonPath("$.errors.assignedTo").exists())
                .andExpect(jsonPath("$.errors.dueDate").exists())
                .andExpect(jsonPath("$.errors.status").exists());
    }

    @Test
    void post_conNombreCorto_devuelve400() throws Exception {
        String shortName = VALID_JSON.replace("Preparar informe", "Corto");

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(shortName))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());
    }

    @Test
    void post_conJsonMalFormado_devuelve400() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{esto no es json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_conFechaInvalida_devuelve400() throws Exception {
        String badDate = VALID_JSON.replace("2026-12-15", "15/12/2026");

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badDate))
                .andExpect(status().isBadRequest());
    }

    @Test
    void post_conContentTypeIncorrecto_devuelve415() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(VALID_JSON))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void put_conIdExistente_devuelve200() throws Exception {
        Task updated = sampleTask(1L);
        updated.setStatus("HECHO");
        when(service.update(eq(1L), any(Task.class))).thenReturn(updated);

        mockMvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON.replace("POR HACER", "HECHO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("HECHO"));
    }

    @Test
    void put_conIdInexistente_devuelve404() throws Exception {
        when(service.update(eq(999L), any(Task.class))).thenThrow(new TaskNotFoundException(999L));

        mockMvc.perform(put("/api/tasks/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No existe una tarea con id 999"));
    }

    @Test
    void put_conIdNoNumerico_devuelve400() throws Exception {
        mockMvc.perform(put("/api/tasks/abc")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void delete_conIdExistente_devuelve204() throws Exception {
        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void delete_conIdInexistente_devuelve404() throws Exception {
        doThrow(new TaskNotFoundException(999L)).when(service).delete(999L);

        mockMvc.perform(delete("/api/tasks/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rutaInexistente_devuelve404() throws Exception {
        mockMvc.perform(get("/api/no-existe"))
                .andExpect(status().isNotFound());
    }

    @Test
    void metodoNoPermitido_devuelve405() throws Exception {
        mockMvc.perform(patch("/api/tasks/1"))
                .andExpect(status().isMethodNotAllowed());
    }
}
