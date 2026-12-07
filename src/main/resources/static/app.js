const API = "/api";
const $ = (id) => document.getElementById(id);
let toastTimer;

function notify(message, isError = false) {
  const toast = $("toast");
  toast.textContent = message;
  toast.style.background = isError ? "#9b3d45" : "#183b50";
  toast.classList.remove("hidden");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.add("hidden"), 3500);
}

async function request(path, options = {}) {
  const response = await fetch(API + path, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options
  });
  const data = response.status === 204 ? null : await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.message || "Something went wrong. Please try again.");
  return data;
}

function showView(view) {
  document.querySelectorAll(".view").forEach(section => section.classList.add("hidden"));
  $(view + "-view").classList.remove("hidden");
  document.querySelectorAll(".nav-link").forEach(button =>
    button.classList.toggle("active", button.dataset.view === view));
  $("page-title").textContent = view.charAt(0).toUpperCase() + view.slice(1);
  if (view === "dashboard") loadDashboard();
  if (view === "patients") loadPatients();
  if (view === "appointments") { loadPatients(); loadAppointments(); }
}

document.querySelectorAll("[data-view]").forEach(button =>
  button.addEventListener("click", () => showView(button.dataset.view)));

async function loadDashboard() {
  try {
    const data = await request("/dashboard");
    $("total-patients").textContent = data.totalPatients;
    $("total-appointments").textContent = data.totalAppointments;
    $("booked-appointments").textContent = data.bookedAppointments;
    $("today-appointments").textContent = data.todayAppointments;
  } catch (error) { notify(error.message, true); }
}

async function loadPatients(search = "") {
  try {
    const patients = await request("/patients?search=" + encodeURIComponent(search));
    $("patient-table").innerHTML = patients.length ? patients.map(patient => `
      <tr><td>${escapeHtml(patient.fullName)}</td><td>${escapeHtml(patient.email)}</td>
      <td>${escapeHtml(patient.phone)}</td><td>${patient.dateOfBirth || "Not provided"}</td></tr>`).join("")
      : '<tr><td colspan="4">No patient records found.</td></tr>';
    $("appointment-patient").innerHTML = '<option value="">Choose patient</option>' +
      patients.map(patient => `<option value="${patient.id}">${escapeHtml(patient.fullName)}</option>`).join("");
  } catch (error) { notify(error.message, true); }
}

async function loadAppointments() {
  try {
    const appointments = await request("/appointments");
    $("appointment-table").innerHTML = appointments.length ? appointments.map(item => `
      <tr><td>${escapeHtml(item.patient.fullName)}</td><td>${escapeHtml(item.doctorName)}</td>
      <td>${new Date(item.appointmentDate).toLocaleString()}</td><td>${escapeHtml(item.reason)}</td>
      <td><span class="status ${item.status}">${item.status}</span></td>
      <td>${item.status === "BOOKED" ? `<button class="table-action" data-complete="${item.id}">Complete</button> <button class="table-action" data-cancel="${item.id}">Cancel</button>` : "—"}</td></tr>`).join("")
      : '<tr><td colspan="6">No appointments have been booked.</td></tr>';
    document.querySelectorAll("[data-complete]").forEach(button =>
      button.addEventListener("click", () => changeStatus(button.dataset.complete, "COMPLETED")));
    document.querySelectorAll("[data-cancel]").forEach(button =>
      button.addEventListener("click", () => changeStatus(button.dataset.cancel, "CANCELLED")));
  } catch (error) { notify(error.message, true); }
}

async function changeStatus(id, status) {
  try {
    await request(`/appointments/${id}/status`, { method: "PATCH", body: JSON.stringify({ status }) });
    notify("Appointment updated.");
    loadAppointments();
    loadDashboard();
  } catch (error) { notify(error.message, true); }
}

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, char =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[char]);
}

$("show-patient-form").addEventListener("click", () => $("patient-form-wrap").classList.toggle("hidden"));
$("cancel-patient").addEventListener("click", () => $("patient-form-wrap").classList.add("hidden"));
$("patient-form").addEventListener("submit", async event => {
  event.preventDefault();
  const form = new FormData(event.target);
  const payload = Object.fromEntries(form.entries());
  if (!payload.dateOfBirth) payload.dateOfBirth = null;
  try {
    await request("/patients", { method: "POST", body: JSON.stringify(payload) });
    event.target.reset();
    $("patient-form-wrap").classList.add("hidden");
    notify("Patient registered successfully.");
    loadPatients($("patient-search").value);
    loadDashboard();
  } catch (error) { notify(error.message, true); }
});

$("patient-search").addEventListener("input", event => loadPatients(event.target.value));
$("show-appointment-form").addEventListener("click", async () => {
  await loadPatients();
  $("appointment-form-wrap").classList.toggle("hidden");
});
$("cancel-appointment").addEventListener("click", () => $("appointment-form-wrap").classList.add("hidden"));
$("appointment-form").addEventListener("submit", async event => {
  event.preventDefault();
  const payload = Object.fromEntries(new FormData(event.target).entries());
  payload.patientId = Number(payload.patientId);
  payload.appointmentDate = payload.appointmentDate;
  try {
    await request("/appointments", { method: "POST", body: JSON.stringify(payload) });
    event.target.reset();
    $("appointment-form-wrap").classList.add("hidden");
    notify("Appointment booked successfully.");
    loadAppointments();
    loadDashboard();
  } catch (error) { notify(error.message, true); }
});

$("today-label").textContent = new Date().toLocaleDateString(undefined, {
  weekday: "long", year: "numeric", month: "long", day: "numeric"
});
loadDashboard();
