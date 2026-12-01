# Planificador de Tareas

Aplicación full-stack para gestionar tareas: crearlas, marcarlas como hechas y eliminarlas. Los datos se guardan en una base de datos relacional y se exponen mediante una API REST consumida por una interfaz web.

## Tecnologías

| Capa | Tecnología |
|---|---|
| Frontend | HTML, CSS (Bootstrap 5) y JavaScript Vanilla (`fetch` + `async/await`) |
| Backend | Java 17, Spring Boot 3 (Web, Data JPA, Validation) |
| Base de datos | MySQL (compatible con PostgreSQL) |
| Pruebas | JUnit 5, Mockito, MockMvc, RestAssured, H2 |
| Herramientas | Maven, Docker, Postman |

## Funcionalidades

- Crear tareas con nombre, descripción, responsable, fecha de entrega y estado.
- Marcar una tarea como `HECHO`.
- Eliminar tareas.
- Persistencia en base de datos: las tareas se conservan al cerrar o refrescar el navegador.
- Validación de datos en el frontend y en el servidor.
- Mensajes de error claros en la interfaz, incluso cuando el backend no está disponible.
- Filtro por estado y búsqueda por nombre en la API.

Estados posibles: `POR HACER`, `EN PROCESO`, `REVISIÓN`, `HECHO`.

## Arquitectura

```
Navegador (HTML + JS Vanilla)
        │  fetch (JSON)
        ▼
TaskController ──► TaskService ──► TaskRepository (JPA) ──► Base de datos
        │
GlobalExceptionHandler  →  respuestas de error consistentes
```

| Componente | Responsabilidad |
|---|---|
| `TaskController` | Expone los endpoints, valida la entrada con `@Valid` y devuelve el código HTTP correcto |
| `TaskService` | Lógica de negocio, por ejemplo lanzar un error 404 si la tarea no existe |
| `TaskRepository` | Acceso a datos con Spring Data JPA |
| `Task` | Entidad con anotaciones de validación |
| `GlobalExceptionHandler` | Convierte excepciones en respuestas JSON con el código adecuado |
| `CorsConfig` | CORS global, con orígenes configurables |

La interfaz solo se actualiza cuando el servidor confirma la operación, de modo que lo que se ve siempre coincide con lo que hay en la base de datos.

## Estructura del proyecto

```
task-planner/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/taskplanner/
│       │   ├── config/        CorsConfig
│       │   ├── controller/    TaskController
│       │   ├── exception/     GlobalExceptionHandler, TaskNotFoundException
│       │   ├── model/         Task
│       │   ├── repository/    TaskRepository
│       │   └── service/       TaskService
│       ├── main/resources/    application.properties
│       └── test/              pruebas automatizadas
├── frontend/
│   ├── index.html
│   └── js/
│       ├── api.js             llamadas a la API
│       ├── taskManager.js     renderizado de tarjetas
│       └── index.js           formulario, validación y eventos
├── postman/                   colección de pruebas de la API
└── docker-compose.yml         MySQL + backend + frontend
```

## API REST

Base: `http://localhost:8080/api/tasks`

| Método | Ruta | Descripción | Éxito | Errores |
|---|---|---|---|---|
| GET | `/api/tasks` | Lista todas las tareas | 200 | |
| GET | `/api/tasks?status=HECHO` | Filtra por estado | 200 | |
| GET | `/api/tasks?name=texto` | Busca por nombre | 200 | |
| POST | `/api/tasks` | Crea una tarea | 201 | 400, 415 |
| PUT | `/api/tasks/{id}` | Actualiza una tarea | 200 | 400, 404, 415 |
| DELETE | `/api/tasks/{id}` | Elimina una tarea | 204 | 400, 404 |

Ejemplo de tarea:

```json
{
  "id": 1,
  "name": "Preparar informe",
  "description": "Redactar el informe final del sprint",
  "assignedTo": "Maria Gonzalez",
  "dueDate": "2026-12-15",
  "status": "POR HACER"
}
```

### Reglas de validación

| Campo | Regla |
|---|---|
| `name` | Obligatorio, entre 9 y 100 caracteres |
| `description` | Obligatorio, entre 16 y 500 caracteres |
| `assignedTo` | Obligatorio, entre 9 y 100 caracteres |
| `dueDate` | Obligatoria, formato `YYYY-MM-DD` |
| `status` | Obligatorio |

### Manejo de errores

| Código | Cuándo ocurre |
|---|---|
| 400 | Campos inválidos, JSON mal formado, fecha con formato incorrecto o id no numérico |
| 404 | Id inexistente o ruta inexistente |
| 405 | Método HTTP no permitido en la ruta |
| 415 | `Content-Type` distinto de `application/json` |
| 500 | Error inesperado del servidor |

Ejemplo de respuesta 400:

```json
{
  "timestamp": "2026-11-30T22:30:00",
  "status": 400,
  "message": "Hay campos inválidos",
  "errors": { "name": "El nombre debe tener entre 9 y 100 caracteres" }
}
```

## Pruebas

**Automatizadas** (`mvn test`, sin necesidad de MySQL, con H2 en memoria):

| Clase | Tipo | Cubre |
|---|---|---|
| `TaskServiceTest` | Unitaria (Mockito) | Lógica del servicio y errores 404 |
| `TaskControllerTest` | MockMvc | Códigos HTTP y formato JSON: 200, 201, 204, 400, 404, 405, 415 |
| `TaskApiIntegrationTest` | Integración (MockMvc + JPA + H2) | Persistencia real de crear, actualizar y eliminar, y CORS |
| `TaskApiRestAssuredTest` | Extremo a extremo | Flujo completo contra el servidor levantado |

**Postman:** la colección `postman/task-planner.postman_collection.json` contiene 13 peticiones con pruebas incluidas, que cubren casos de éxito y de error de todos los endpoints.

## Ejecución

Con Docker:

```bash
docker compose up --build
```

- Frontend: http://localhost:5500
- Backend: http://localhost:8080

Sin Docker: se necesita Java 17+, Maven y una base MySQL llamada `task_planner_db`; luego `mvn spring-boot:run` en `backend/` y servir `frontend/` en el puerto 5500 (por ejemplo, con Live Server).

### Configuración por variables de entorno

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `PORT` | Puerto del servidor | `8080` |
| `DB_URL` | URL JDBC de la base de datos | MySQL local |
| `DB_USERNAME` / `DB_PASSWORD` | Credenciales de la base | `root` / `tu_password` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos, separados por comas | `localhost:5500`, `3000`, `8081` |

## Evolución del proyecto

1. **Sprint 2:** lógica en JavaScript Vanilla con validación, clase `TaskManager`, tarjetas y eliminación.
2. **Tareas 7 y 8:** actualización de estado y persistencia en `localStorage`.
3. **Sprint 4:** backend en Spring Boot con base de datos relacional; el frontend reemplaza `localStorage` por llamadas a la API.
