package com.taskplanner;

import com.taskplanner.repository.TaskRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Pruebas de extremo a extremo con RestAssured: arrancan el servidor real en un
 * puerto aleatorio y hacen peticiones HTTP de verdad, igual que Postman.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskApiRestAssuredTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TaskRepository repository;

    private final Map<String, Object> validTask = Map.of(
            "name", "Preparar informe",
            "description", "Redactar el informe final del sprint",
            "assignedTo", "Maria Gonzalez",
            "dueDate", "2026-12-15",
            "status", "POR HACER"
    );

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.basePath = "/api/tasks";
        repository.deleteAll();
    }

    @Test
    void flujoCompleto_crear_listar_actualizar_eliminar() {
        // Crear -> 201
        int id = given().contentType(ContentType.JSON).body(validTask)
                .when().post()
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Preparar informe"))
                .extract().path("id");

        // Listar -> 200 con 1 elemento
        given().when().get()
                .then().statusCode(200)
                .body("$", hasSize(1));

        // Actualizar -> 200 con el nuevo estado
        Map<String, Object> done = Map.of(
                "name", "Preparar informe",
                "description", "Redactar el informe final del sprint",
                "assignedTo", "Maria Gonzalez",
                "dueDate", "2026-12-15",
                "status", "HECHO"
        );
        given().contentType(ContentType.JSON).body(done)
                .when().put("/" + id)
                .then().statusCode(200)
                .body("status", equalTo("HECHO"));

        // Eliminar -> 204 y luego la lista queda vacía
        given().when().delete("/" + id)
                .then().statusCode(204);

        given().when().get()
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void crearConCuerpoVacio_devuelve400() {
        given().contentType(ContentType.JSON).body("{}")
                .when().post()
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("errors.name", notNullValue());
    }

    @Test
    void actualizarIdInexistente_devuelve404() {
        given().contentType(ContentType.JSON).body(validTask)
                .when().put("/9999")
                .then().statusCode(404);
    }

    @Test
    void eliminarIdInexistente_devuelve404() {
        given().when().delete("/9999")
                .then().statusCode(404)
                .body("message", equalTo("No existe una tarea con id 9999"));
    }
}
