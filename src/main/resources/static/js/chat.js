import { escapeHtml, formatTime } from "./ui.js";

/**
 * Builds the chat surface: message bubbles, typing indicator and quick replies.
 */
export function createChat({ messagesEl, suggestionsEl, formEl, inputEl, onSend }) {
  let typingEl = null;

  function scrollToBottom() {
    messagesEl.scrollTop = messagesEl.scrollHeight;
  }

  function avatarFor(role) {
    return role === "bot"
      ? '<div class="avatar bot-avatar" aria-hidden="true">\u{1F916}</div>'
      : '<div class="avatar user-avatar" aria-hidden="true">You</div>';
  }

  function addMessage(text, role = "bot") {
    const element = document.createElement("div");
    element.className = `msg ${role}`;
    element.innerHTML = `
      ${role === "bot" ? avatarFor(role) : ""}
      <div class="bubble-wrap">
        <div class="bubble">${escapeHtml(text)}</div>
        <time class="stamp">${formatTime()}</time>
      </div>
      ${role === "user" ? avatarFor(role) : ""}`;
    messagesEl.appendChild(element);
    scrollToBottom();
    return element;
  }

  /** Trusted HTML (already escaped by the caller) for rich cards. */
  function addHtml(html, role = "bot") {
    const element = document.createElement("div");
    element.className = `msg ${role}`;
    element.innerHTML = `
      ${role === "bot" ? avatarFor(role) : ""}
      <div class="bubble-wrap">
        <div class="bubble bubble-rich">${html}</div>
        <time class="stamp">${formatTime()}</time>
      </div>`;
    messagesEl.appendChild(element);
    scrollToBottom();
    return element;
  }

  function showTyping() {
    if (typingEl) {
      return;
    }
    typingEl = document.createElement("div");
    typingEl.className = "msg bot typing-msg";
    typingEl.innerHTML = `
      <div class="avatar bot-avatar" aria-hidden="true">\u{1F916}</div>
      <div class="bubble typing" aria-label="Assistant is typing">
        <span></span><span></span><span></span>
      </div>`;
    messagesEl.appendChild(typingEl);
    scrollToBottom();
  }

  function hideTyping() {
    if (typingEl) {
      typingEl.remove();
      typingEl = null;
    }
  }

  function setSuggestions(list) {
    suggestionsEl.innerHTML = "";
    (list || []).slice(0, 8).forEach((text) => {
      const chip = document.createElement("button");
      chip.type = "button";
      chip.className = "chip";
      chip.textContent = text;
      chip.addEventListener("click", () => onSend(text));
      suggestionsEl.appendChild(chip);
    });
  }

  formEl.addEventListener("submit", (event) => {
    event.preventDefault();
    const value = inputEl.value.trim();
    if (!value) {
      return;
    }
    inputEl.value = "";
    onSend(value);
  });

  return { addMessage, addHtml, showTyping, hideTyping, setSuggestions, scrollToBottom };
}
