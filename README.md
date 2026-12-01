# Planificador de Tareas — Full-Stack (Sprint 4)

JavaScript Vanilla (frontend) + Spring Boot (API REST) + MySQL/PostgreSQL.

```
task-planner/
├── docker-compose.yml               MySQL + backend + frontend con un comando
├── postman/                         Colección de Postman con tests automáticos
├── backend/                         Spring Boot (puerto 8080)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/taskplanner/
│       │   ├── TaskPlannerApplication.java
│       │   ├── config/CorsConfig.java                CORS global
│       │   ├── model/Task.java                       entidad + validaciones
│       │   ├── repository/TaskRepository.java        JpaRepository
│       │   ├── service/TaskService.java              lógica de negocio
│       │   ├── controller/TaskController.java        /api/tasks
│       │   └── exception/                            @RestControllerAdvice (400/404/405/415/500)
│       ├── main/resources/application.properties
│       └── test/                                     JUnit + Mockito + MockMvc + RestAssured (H2)
└── frontend/
    ├── index.html
    └── js/
        ├── api.js            fetch + async/await
        ├── taskManager.js    render de tarjetas
        └── index.js          formulario, validación, eventos
```

## Arquitectura

```
Navegador (HTML + JS Vanilla)
        │  fetch  (JSON)
        ▼
TaskController  ──►  TaskService  ──►  TaskRepository (JPA)  ──►  MySQL / PostgreSQL
        │
GlobalExceptionHandler  (convierte errores en 400 / 404 / 405 / 415 / 500)
```

- **Controller:** recibe HTTP, valida con `@Valid` y devuelve el código correcto.
- **Service:** contiene la lógica (por ejemplo, lanzar `TaskNotFoundException` si el id no existe).
- **Repository:** acceso a la base de datos, sin escribir SQL.
- **Frontend:** la interfaz solo cambia cuando el backend responde con éxito.

## Opción A: ejecutar con Docker (la más simple)

```bash
docker compose up --build
```

Abre http://localhost:5500. El backend queda en http://localhost:8080.

## Opción B: ejecutar manualmente

1. Crea la base: `CREATE DATABASE task_planner_db CHARACTER SET utf8mb4;`
2. Define usuario y contraseña, ya sea editando `application.properties` o con variables de entorno
   `DB_USERNAME` y `DB_PASSWORD`.
3. Backend (Java 17+ y Maven): `cd backend && mvn spring-boot:run`
4. Frontend: sírvelo con Live Server (puerto 5500) o `npx serve frontend`.

Para PostgreSQL, cambia el driver en `pom.xml` (`org.postgresql:postgresql`) y define
`DB_URL=jdbc:postgresql://localhost:5432/task_planner_db`. Hibernate crea la tabla `tasks` al arrancar.

### Variables de entorno (útiles para desplegar)

| Variable | Para qué sirve | Valor por defecto |
|---|---|---|
| `PORT` | Puerto del servidor | `8080` |
| `DB_URL` | URL JDBC de la base | MySQL local |
| `DB_USERNAME` / `DB_PASSWORD` | Credenciales | `root` / `tu_password` |
| `CORS_ALLOWED_ORIGINS` | Orígenes del frontend, separados por comas | `localhost:5500`, `3000`, `8081` y otros |

Si despliegas el frontend, cambia `API_URL` en `frontend/js/api.js` por la URL pública del backend.

## Endpoints

| Método | Ruta | Éxito | Errores |
|---|---|---|---|
| GET | `/api/tasks` | 200 | |
| POST | `/api/tasks` | 201 | 400, 415 |
| PUT | `/api/tasks/{id}` | 200 | 400, 404, 415 |
| DELETE | `/api/tasks/{id}` | 204 | 400, 404 |

Extras: `GET /api/tasks?status=HECHO` y `GET /api/tasks?name=texto`.
Rutas inexistentes devuelven 404, métodos no permitidos 405 y errores inesperados 500.

Ejemplo de cuerpo JSON:

```json
{
  "name": "Preparar informe",
  "description": "Redactar el informe final del sprint",
  "assignedTo": "Maria Gonzalez",
  "dueDate": "2026-12-15",
  "status": "POR HACER"
}
```

Ejemplo de error 400:

```json
{
  "timestamp": "2026-11-30T22:30:00",
  "status": 400,
  "message": "Hay campos inválidos",
  "errors": { "name": "El nombre debe tener entre 9 y 100 caracteres" }
}
```

## Pruebas

### Automatizadas (JUnit, Mockito, MockMvc, RestAssured)

```bash
cd backend
mvn test
```

No necesitan MySQL: usan H2 en memoria.

| Clase | Tipo | Qué prueba |
|---|---|---|
| `TaskServiceTest` | Unitaria (Mockito) | Lógica del servicio, incluido el 404 |
| `TaskControllerTest` | MockMvc | Códigos HTTP y JSON: 200, 201, 204, 400, 404, 405, 415 |
| `TaskApiIntegrationTest` | Integración (MockMvc + JPA + H2) | Que los datos se guarden, actualicen y borren, y el CORS |
| `TaskApiRestAssuredTest` | Extremo a extremo (servidor real) | Flujo crear, listar, actualizar y eliminar |

### Postman

1. Arranca el backend.
2. Importa `postman/task-planner.postman_collection.json`.
3. Ejecuta la colección con el **Collection Runner**, en orden. Cada petición trae sus tests (código HTTP esperado).

| # | Petición | Resultado esperado |
|---|---|---|
| 1 | POST tarea válida | 201 |
| 2 | GET todas | 200 (incluye la tarea creada) |
| 3 | GET filtrando por estado | 200 |
| 4 | PUT marcar como HECHO | 200 |
| 5 | POST cuerpo vacío | 400 |
| 6 | POST nombre corto | 400 |
| 7 | POST fecha inválida | 400 |
| 8 | PUT id inexistente | 404 |
| 9 | PUT id no numérico | 400 |
| 10 | DELETE tarea | 204 |
| 11 | DELETE la misma otra vez | 404 |
| 12 | DELETE id inexistente | 404 |
| 13 | PATCH (no permitido) | 405 |

Para demostrar la persistencia, revisa con `SELECT * FROM tasks;` en tu gestor después de las peticiones 1, 4 y 10.

### Manuales en la interfaz

1. Enviar el formulario vacío: aparecen los errores de validación.
2. Crear tarea, marcar como hecha, eliminar y refrescar con F5.
3. Detener el backend y recargar: aparece el mensaje de conexión.

## Despliegue (bono)

El `Dockerfile` del backend y las variables de entorno dejan el proyecto listo para Render o Railway:
backend con el `Dockerfile`, base de datos administrada (MySQL o PostgreSQL) y el frontend en Netlify o Vercel.
No olvides `CORS_ALLOWED_ORIGINS` con la URL del frontend y `API_URL` en `api.js`.
