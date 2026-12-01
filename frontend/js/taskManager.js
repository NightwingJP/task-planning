// ============================================================
// taskManager.js
// Ya no genera IDs ni usa LocalStorage: la fuente de verdad es la base de datos.
// TaskManager conserva en memoria la última lista recibida del servidor
// y se encarga de dibujarla.
// ============================================================

// Escapa texto para que lo escrito por el usuario no se interprete como HTML
const escapeHtml = (text) =>
  String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');

// Crea el HTML de la tarjeta. Usa los nombres de campo del backend:
// id, name, description, assignedTo, dueDate, status
const createTaskHtml = (task) => {
  const isDone = task.status === 'HECHO';
  return `
    <div class="col-md-6 col-lg-4" data-task-id="${task.id}">
      <div class="card h-100 ${isDone ? 'border-success' : ''}">
        <div class="card-body">
          <h5 class="card-title">${escapeHtml(task.name)}</h5>
          <p class="card-text">${escapeHtml(task.description)}</p>
          <ul class="list-unstyled small mb-3">
            <li><strong>Asignado a:</strong> ${escapeHtml(task.assignedTo)}</li>
            <li><strong>Entrega:</strong> ${escapeHtml(task.dueDate)}</li>
            <li><strong>Estado:</strong>
              <span class="badge ${isDone ? 'bg-success' : 'bg-secondary'}">${escapeHtml(task.status)}</span>
            </li>
          </ul>
          ${
            isDone
              ? ''
              : '<button type="button" class="btn btn-success btn-sm done-button">Marcar como hecha</button>'
          }
          <button type="button" class="btn btn-outline-danger btn-sm delete-button">Eliminar</button>
        </div>
      </div>
    </div>
  `;
};

class TaskManager {
  constructor() {
    this.tasks = [];
  }

  // Reemplaza la lista local con lo que devolvió el servidor
  setTasks(tasks) {
    this.tasks = tasks;
  }

  getAllTasks() {
    return this.tasks;
  }

  getTasksWithStatus(status) {
    return this.tasks.filter((task) => task.status === status);
  }

  getTaskById(taskId) {
    return this.tasks.find((task) => task.id === taskId);
  }

  // Dibuja todas las tarjetas a partir de this.tasks
  render() {
    const list = document.querySelector('#task-list');

    if (this.tasks.length === 0) {
      list.innerHTML = '<p class="text-muted">Todavía no hay tareas. ¡Crea la primera!</p>';
      return;
    }

    list.innerHTML = this.tasks.map(createTaskHtml).join('');
  }
}
