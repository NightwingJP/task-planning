// ============================================================
// index.js
// Conecta formulario + validación + API + TaskManager.
// Regla del sprint: la interfaz solo se actualiza cuando el backend responde con éxito.
// ============================================================

const taskManager = new TaskManager();

const form = document.querySelector('#task-form');
const errorBox = document.querySelector('#form-errors');
const appMessage = document.querySelector('#app-message');
const taskList = document.querySelector('#task-list');
const submitButton = document.querySelector('#submit-button');

const nameInput = document.querySelector('#task-name');
const descriptionInput = document.querySelector('#task-description');
const assignedInput = document.querySelector('#task-assigned');
const dueDateInput = document.querySelector('#task-due-date');
const statusInput = document.querySelector('#task-status');

// ---------- Mensajes visibles para el usuario ----------

function showMessage(text, type = 'danger') {
  appMessage.className = `alert alert-${type}`;
  appMessage.textContent = text;
}

function clearMessage() {
  appMessage.className = 'alert d-none';
  appMessage.textContent = '';
}

// ---------- Validación del formulario (Sprint 2, Tarea 1) ----------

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
    // textContent por nodo: nunca se inyecta HTML
    errorBox.innerHTML = '';
    errors.forEach((msg) => {
      const line = document.createElement('div');
      line.textContent = msg;
      errorBox.appendChild(line);
    });
    errorBox.classList.remove('d-none');
    return false;
  }

  errorBox.innerHTML = '';
  errorBox.classList.add('d-none');
  return true;
}

// ---------- Carga inicial (DOMContentLoaded) ----------

async function loadTasks() {
  try {
    const tasks = await fetchTasks();
    taskManager.setTasks(tasks);
    taskManager.render();
    clearMessage();
  } catch (error) {
    taskManager.setTasks([]);
    taskManager.render();
    showMessage(error.message);
  }
}

document.addEventListener('DOMContentLoaded', loadTasks);

// ---------- Crear tarea (POST) ----------

form.addEventListener('submit', async (event) => {
  event.preventDefault();

  if (!validateTaskForm()) {
    return;
  }

  const newTask = {
    name: nameInput.value.trim(),
    description: descriptionInput.value.trim(),
    assignedTo: assignedInput.value.trim(),
    dueDate: dueDateInput.value, // "YYYY-MM-DD"
    status: statusInput.value,
  };

  submitButton.disabled = true; // evita envíos dobles mientras responde el servidor
  try {
    const created = await createTask(newTask);
    taskManager.setTasks([...taskManager.getAllTasks(), created]);
    taskManager.render();
    form.reset();
    clearMessage();
  } catch (error) {
    showMessage(error.message);
  } finally {
    submitButton.disabled = false;
  }
});

// ---------- Completar (PUT) y eliminar (DELETE) con delegación de eventos ----------

taskList.addEventListener('click', async (event) => {
  const target = event.target;
  const isDoneButton = target.classList.contains('done-button');
  const isDeleteButton = target.classList.contains('delete-button');

  if (!isDoneButton && !isDeleteButton) {
    return;
  }

  const taskElement = target.closest('[data-task-id]');
  const taskId = Number(taskElement.dataset.taskId);

  target.disabled = true;
  try {
    if (isDoneButton) {
      const task = taskManager.getTaskById(taskId);
      // PUT reemplaza el recurso completo, así que se envían todos los campos
      const updated = await updateTaskOnServer(taskId, { ...task, status: 'HECHO' });
      taskManager.setTasks(
        taskManager.getAllTasks().map((t) => (t.id === taskId ? updated : t))
      );
    } else {
      await deleteTaskOnServer(taskId);
      taskManager.setTasks(taskManager.getAllTasks().filter((t) => t.id !== taskId));
    }
    taskManager.render();
    clearMessage();
  } catch (error) {
    target.disabled = false;
    showMessage(error.message);
    // Si el id ya no existe en la base (404), resincroniza la lista
    await loadTasksSilently();
  }
});

// Recarga la lista sin pisar el mensaje de error que se acaba de mostrar
async function loadTasksSilently() {
  try {
    taskManager.setTasks(await fetchTasks());
    taskManager.render();
  } catch (e) {
    // el backend sigue caído: se mantiene el mensaje ya mostrado
  }
}
