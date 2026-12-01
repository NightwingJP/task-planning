// ============================================================
// api.js
// Sprint 4, Tarea 2, Paso 1: servicio que centraliza los fetch a la API.
// Todas las funciones son async y lanzan un Error con un mensaje legible
// para el usuario; index.js decide cómo mostrarlo.
// ============================================================

const API_URL = 'http://localhost:8080/api/tasks';

// Construye un mensaje claro a partir de la respuesta de error del backend
async function buildErrorMessage(response) {
  let body = null;
  try {
    body = await response.json();
  } catch (e) {
    // la respuesta no traía JSON
  }

  if (body && body.errors) {
    return Object.values(body.errors).join(' · ');
  }
  if (body && body.message) {
    return body.message;
  }
  return `El servidor respondió con el código ${response.status}.`;
}

// Envuelve fetch para distinguir "backend apagado" de "backend rechazó la petición"
async function request(url, options = {}) {
  let response;
  try {
    response = await fetch(url, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    });
  } catch (error) {
    throw new Error(
      'No se pudo conectar con el servidor. Verifica que el backend esté encendido en http://localhost:8080.'
    );
  }

  if (!response.ok) {
    throw new Error(await buildErrorMessage(response));
  }

  // 204 No Content (DELETE) no trae cuerpo
  if (response.status === 204) {
    return null;
  }
  return response.json();
}

// GET /api/tasks
async function fetchTasks() {
  return request(API_URL);
}

// POST /api/tasks
async function createTask(task) {
  return request(API_URL, { method: 'POST', body: JSON.stringify(task) });
}

// PUT /api/tasks/{id}
async function updateTaskOnServer(id, task) {
  return request(`${API_URL}/${id}`, { method: 'PUT', body: JSON.stringify(task) });
}

// DELETE /api/tasks/{id}
async function deleteTaskOnServer(id) {
  return request(`${API_URL}/${id}`, { method: 'DELETE' });
}
