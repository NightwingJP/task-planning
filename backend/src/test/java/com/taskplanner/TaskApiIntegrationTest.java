package com.taskplanner;

import com.jayway.jsonpath.JsonPath;
import com.taskplanner.model.Task;
import com.taskplanner.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integración: controlador + servicio + JPA + base de datos (H2 en memoria).
 * Comprueba que los datos realmente quedan guardados, actualizados y borrados.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskApiIntegrationTest {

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

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    private long createTaskAndReturnId() throws Exception {
        String response = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    @Test
    void crear_persisteLaTareaEnLaBaseDeDatos() throws Exception {
        long id = createTaskAndReturnId();

        Task stored = repository.findById(id).orElseThrow();
        assertEquals("Preparar informe", stored.getName());
        assertEquals("POR HACER", stored.getStatus());
        assertEquals(1, repository.count());
    }

    @Test
    void listar_devuelveLasTareasGuardadas() throws Exception {
        createTaskAndReturnId();
        createTaskAndReturnId();

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void actualizar_cambiaElEstadoEnLaBaseDeDatos() throws Exception {
        long id = createTaskAndReturnId();

        mockMvc.perform(put("/api/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON.replace("POR HACER", "HECHO")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("HECHO"));

        assertEquals("HECHO", repository.findById(id).orElseThrow().getStatus());
    }

    @Test
    void eliminar_borraLaTareaDeLaBaseDeDatos() throws Exception {
        long id = createTaskAndReturnId();

        mockMvc.perform(delete("/api/tasks/" + id))
                .andExpect(status().isNoContent());

        assertTrue(repository.findById(id).isEmpty());
    }

    @Test
    void actualizarOEliminarIdInexistente_devuelve404() throws Exception {
        mockMvc.perform(put("/api/tasks/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/tasks/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearConDatosInvalidos_noGuardaNada() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        assertEquals(0, repository.count());
    }

    @Test
    void filtrarPorEstado_devuelveSoloLasCoincidencias() throws Exception {
        createTaskAndReturnId(); // POR HACER
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON.replace("POR HACER", "HECHO")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/tasks").param("status", "HECHO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("HECHO"));
    }

    @Test
    void cors_permiteElOrigenDelFrontend() throws Exception {
        mockMvc.perform(get("/api/tasks").header("Origin", "http://localhost:5500"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
    }
}
