/** Small presentation helpers shared by the UI modules. */

export function money(value) {
  return `\u20B9${Number(value || 0).toFixed(2)}`;
}

export function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, (ch) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  })[ch]);
}

export function formatTime(date = new Date()) {
  return date.toLocaleTimeString("en-IN", { hour: "numeric", minute: "2-digit" });
}

export function formatDate(value) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleString("en-IN", {
    day: "numeric", month: "short", year: "numeric", hour: "numeric", minute: "2-digit",
  });
}

export function spiceLabel(level) {
  if (!level) return "Mild";
  return "🌶".repeat(Math.min(5, Number(level) || 0));
}

let toastTimer = null;

export function toast(message, type = "error") {
  const element = document.getElementById("toast");
  if (!element) return;
  element.textContent = message;
  element.className = `toast show ${type}`;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => {
    element.className = "toast";
  }, 3200);
}

/** Opens a modal and its backdrop together. */
export function openModal(modal, backdrop) {
  if (modal) modal.classList.add("open");
  if (backdrop) backdrop.classList.remove("hidden");
  document.body.classList.add("modal-open");
}

export function closeModal(modal, backdrop) {
  if (modal) modal.classList.remove("open");
  if (backdrop) backdrop.classList.add("hidden");
  document.body.classList.remove("modal-open");
}
