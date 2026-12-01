# Planificador de Tareas — Full-Stack (Sprint 4)

JavaScript Vanilla (frontend) + Spring Boot (API REST) + MySQL/PostgreSQL.

```
task-planner/
├── backend/                         Spring Boot (puerto 8080)
│   ├── pom.xml
│   └── src/main/
│       ├── resources/application.properties
│       └── java/com/taskplanner/
│           ├── TaskPlannerApplication.java
│           ├── model/Task.java                       entidad + validaciones
│           ├── repository/TaskRepository.java        JpaRepository
│           ├── service/TaskService.java              lógica de negocio
│           ├── controller/TaskController.java        /api/tasks + CORS
│           └── exception/                            @RestControllerAdvice (400/404/500)
└── frontend/
    ├── index.html
    └── js/
        ├── api.js            fetch + async/await
        ├── taskManager.js    render de tarjetas
        └── index.js          formulario, validación, eventos
```

## 1. Base de datos

MySQL:

```sql
CREATE DATABASE task_planner_db CHARACTER SET utf8mb4;
```

Edita usuario y contraseña en `backend/src/main/resources/application.properties`.
Para PostgreSQL, usa las líneas comentadas de ese archivo y cambia el driver en `pom.xml`
(`org.postgresql:postgresql`). Hibernate crea la tabla `tasks` al arrancar (`ddl-auto=update`).

## 2. Backend

Requiere Java 17+ y Maven.

```bash
cd backend
mvn spring-boot:run
```

## 3. Frontend

Sírvelo con Live Server (VS Code, puerto 5500) o `npx serve frontend`.
El CORS del backend permite `localhost:5500`, `127.0.0.1:5500`, `localhost:3000`
y `localhost:8081`. Si usas otro puerto, agrégalo en `@CrossOrigin` de `TaskController`.

## Endpoints

| Método | Ruta | Éxito | Errores |
|---|---|---|---|
| GET | `/api/tasks` | 200 | |
| POST | `/api/tasks` | 201 | 400 |
| PUT | `/api/tasks/{id}` | 200 | 400, 404 |
| DELETE | `/api/tasks/{id}` | 204 | 404 |

Extras opcionales: `GET /api/tasks?status=HECHO` y `GET /api/tasks?name=texto`.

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

## Pruebas sugeridas

1. **Postman:** crear (201), listar (200), cuerpo vacío (400), `PUT /api/tasks/9999` (404), `DELETE /api/tasks/9999` (404).
2. **Base de datos:** `SELECT * FROM tasks;` tras cada operación.
3. **Interfaz:** crear tarea → marcar como hecha → eliminar → F5.
4. **Backend apagado:** detén Spring Boot y recarga la página; debe aparecer el mensaje de conexión.
5. **Formulario vacío:** deben aparecer los errores de validación.
