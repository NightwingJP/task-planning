// ============================================================
// taskManager.js
// Sprint 2 (Tareas 2, 3, 4) + Tarea 7 (actualizar) + Tarea 8 (localStorage)
// ============================================================

const STORAGE_KEY_TASKS = 'tasks';
const STORAGE_KEY_ID = 'currentId';

// Escapa texto para que lo escrito por el usuario no se interprete como HTML
const escapeHtml = (text) =>
  String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');

// Tarea 3, Paso 2 + Tarea 4, Paso 1 + Tarea 7, Pasos 1 y 3:
// crea el HTML de la tarjeta. Recibe un objeto tarea y devuelve el string HTML.
const createTaskHtml = (task) => {
  const isDone = task.estado === 'HECHO';
  return `
    <div class="col-md-6 col-lg-4" data-task-id="${task.id}">
      <div class="card h-100 ${isDone ? 'border-success' : ''}">
        <div class="card-body">
          <h5 class="card-title">${escapeHtml(task.nombre)}</h5>
          <p class="card-text">${escapeHtml(task.descripcion)}</p>
          <ul class="list-unstyled small mb-3">
            <li><strong>Asignado a:</strong> ${escapeHtml(task.asignadoA)}</li>
            <li><strong>Entrega:</strong> ${escapeHtml(task.fechaDeEntrega)}</li>
            <li><strong>Estado:</strong>
              <span class="badge ${isDone ? 'bg-success' : 'bg-secondary'}">${escapeHtml(task.estado)}</span>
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
    // Tarea 2: array interno en memoria + contador para IDs únicos
    this.tasks = [];
    this.currentId = 0;
  }

  // Devuelve todas las tareas
  getAllTasks() {
    return this.tasks;
  }

  // Devuelve las tareas con el estado indicado
  getTasksWithStatus(status) {
    return this.tasks.filter((task) => task.estado === status);
  }

  // Tarea 7, Paso 4: busca una tarea por su id
  getTaskById(taskId) {
    let foundTask;
    for (const task of this.tasks) {
      if (task.id === taskId) {
        foundTask = task;
      }
    }
    return foundTask;
  }

  // Tarea 3, Paso 4: asigna un id único e incremental y agrega la tarea
  // task = { nombre, descripcion, asignadoA, fechaDeEntrega, estado }
  addTask(task) {
    const newTask = {
      id: this.currentId++,
      nombre: task.nombre,
      descripcion: task.descripcion,
      asignadoA: task.asignadoA,
      fechaDeEntrega: task.fechaDeEntrega, // string "YYYY-MM-DD": compatible con JSON
      estado: task.estado,
    };
    this.tasks.push(newTask);
    return newTask;
  }

  // Tarea 4, Paso 3: elimina la tarea del array
  deleteTask(taskId) {
    this.tasks = this.tasks.filter((task) => task.id !== taskId);
  }

  // Tarea 7, Paso 5: actualiza el estado de una tarea
  updateTask(taskId, status) {
    const task = this.getTaskById(taskId);
    if (task) {
      task.estado = status;
    }
  }

  // Actualiza la persona asignada
  assignTask(taskId, assignee) {
    const task = this.getTaskById(taskId);
    if (task) {
      task.asignadoA = assignee;
    }
  }

  // Dibuja todas las tarjetas a partir de this.tasks
  render() {
    const list = document.querySelector('#task-list');
    list.innerHTML = ''; // limpiar para no duplicar tarjetas
    for (const task of this.tasks) {
      list.innerHTML += createTaskHtml(task);
    }
  }

  // Tarea 8, Paso 1: guardar en localStorage
  save() {
    localStorage.setItem(STORAGE_KEY_TASKS, JSON.stringify(this.tasks));
    localStorage.setItem(STORAGE_KEY_ID, String(this.currentId));
  }

  // Tarea 8, Paso 3: cargar desde localStorage
  load() {
    const tasksJSON = localStorage.getItem(STORAGE_KEY_TASKS);
    if (tasksJSON) {
      try {
        this.tasks = JSON.parse(tasksJSON);
      } catch (error) {
        console.error('Error al leer las tareas guardadas:', error);
        this.tasks = [];
      }
    }

    const savedId = localStorage.getItem(STORAGE_KEY_ID);
    if (savedId !== null) {
      this.currentId = Number(savedId);
    }
  }
}
