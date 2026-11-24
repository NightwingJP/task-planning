// ============================================================
// index.js
// Conecta el formulario, la validación y el TaskManager
// ============================================================

const taskManager = new TaskManager();

// Tarea 8, Paso 4: primero cargar, luego renderizar
taskManager.load();
taskManager.render();

const form = document.querySelector('#task-form');
const errorBox = document.querySelector('#form-errors');
const taskList = document.querySelector('#task-list');

const nameInput = document.querySelector('#task-name');
const descriptionInput = document.querySelector('#task-description');
const assignedInput = document.querySelector('#task-assigned');
const dueDateInput = document.querySelector('#task-due-date');
const statusInput = document.querySelector('#task-status');

// Tarea 1: valida el formulario y muestra mensajes de error significativos.
// Devuelve true si todo es válido, false si alguno es inválido.
function validateTaskForm() {
  const errors = [];

  if (nameInput.value.trim().length <= 8) {
    errors.push('El nombre no puede estar en blanco y debe tener más de 8 caracteres.');
  }
  if (descriptionInput.value.trim().length <= 15) {
    errors.push('La descripción no puede estar en blanco y debe tener más de 15 caracteres.');
  }
  if (assignedInput.value.trim().length <= 8) {
    errors.push('El campo "Asignado a" no puede estar en blanco y debe tener más de 8 caracteres.');
  }
  if (dueDateInput.value.trim() === '') {
    errors.push('La fecha de entrega no puede estar en blanco.');
  }
  if (statusInput.value === '') {
    errors.push('Debes seleccionar un estado.');
  }

  if (errors.length > 0) {
    errorBox.innerHTML = errors.map((msg) => `<div>${msg}</div>`).join('');
    errorBox.classList.remove('d-none');
    return false;
  }

  errorBox.innerHTML = '';
  errorBox.classList.add('d-none');
  return true;
}

// Tarea 3, Paso 1: listener del formulario
form.addEventListener('submit', (event) => {
  event.preventDefault();

  if (!validateTaskForm()) {
    return; // si falla la validación, no se agrega la tarea
  }

  taskManager.addTask({
    nombre: nameInput.value.trim(),
    descripcion: descriptionInput.value.trim(),
    asignadoA: assignedInput.value.trim(),
    fechaDeEntrega: dueDateInput.value,
    estado: statusInput.value,
  });

  taskManager.render();
  taskManager.save(); // Tarea 8, Paso 2
  form.reset();
});

// Tareas 4 y 7: un único listener en la lista (delegación de eventos)
taskList.addEventListener('click', (event) => {
  const target = event.target;
  const isDoneButton = target.classList.contains('done-button');
  const isDeleteButton = target.classList.contains('delete-button');

  if (!isDoneButton && !isDeleteButton) {
    return;
  }

  // Recorrido del DOM: sube hasta el contenedor que tiene el data-task-id
  const taskElement = target.closest('[data-task-id]');
  const taskId = Number(taskElement.dataset.taskId); // string -> number

  if (isDoneButton) {
    taskManager.updateTask(taskId, 'HECHO');
  } else if (isDeleteButton) {
    taskManager.deleteTask(taskId);
  }

  taskManager.render();
  taskManager.save(); // Tarea 8, Paso 2
});
