import { api } from "./api.js";
import { createChat } from "./chat.js";
import { renderMenu, renderMenuSkeleton, renderCategories } from "./menu.js";
import { renderCart } from "./cart.js";
import {
  escapeHtml, money, formatDate, toast, openModal, closeModal, spiceLabel,
} from "./ui.js";

/* ------------------------------------------------------------------ */
/* Session                                                              */
/* ------------------------------------------------------------------ */

const SESSION_KEY = "foodbot.sessionId";

function createSessionId() {
  if (window.crypto && typeof window.crypto.randomUUID === "function") {
    return window.crypto.randomUUID();
  }
  return `s-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`;
}

let sessionId = localStorage.getItem(SESSION_KEY);
if (!sessionId) {
  sessionId = createSessionId();
  localStorage.setItem(SESSION_KEY, sessionId);
}

/* ------------------------------------------------------------------ */
/* DOM + state                                                          */
/* ------------------------------------------------------------------ */

const els = {
  messages: document.getElementById("messages"),
  suggestions: document.getElementById("suggestions"),
  form: document.getElementById("chat-form"),
  input: document.getElementById("chat-input"),
  menuGrid: document.getElementById("menu-grid"),
  search: document.getElementById("menu-search"),
  veg: document.getElementById("veg-only"),
  sort: document.getElementById("sort-select"),
  categories: document.getElementById("category-filters"),
  subtitle: document.getElementById("catalog-subtitle"),
  ordersList: document.getElementById("orders-list"),
  cartLines: document.getElementById("cart-lines"),
  cartFooter: document.getElementById("cart-footer"),
  cartCounts: Array.from(document.querySelectorAll("[data-cart-count]")),
  cartDrawer: document.getElementById("cart-drawer"),
  cartOverlay: document.getElementById("cart-overlay"),
  detailModal: document.getElementById("detail-modal"),
  detailOverlay: document.getElementById("detail-overlay"),
  detailContent: document.getElementById("detail-content"),
  checkoutModal: document.getElementById("checkout-modal"),
  checkoutOverlay: document.getElementById("checkout-overlay"),
  checkoutForm: document.getElementById("checkout-form"),
};

let cartState = { lines: [], itemCount: 0, subtotal: 0, discountCode: null };
let allMenuItems = [];
let menuItems = [];
let categories = [];
let activeCategory = "All";
let searchTimer = null;

const STAGES = [
  "Order placed", "Restaurant confirmed", "Preparing", "Out for delivery", "Delivered",
];

const chat = createChat({
  messagesEl: els.messages,
  suggestionsEl: els.suggestions,
  formEl: els.form,
  inputEl: els.input,
  onSend: sendMessage,
});

/* ------------------------------------------------------------------ */
/* Navigation + overlays                                                */
/* ------------------------------------------------------------------ */

function setTab(name) {
  document.querySelectorAll(".tab").forEach((tab) => {
    const active = tab.dataset.tab === name;
    tab.classList.toggle("active", active);
    tab.setAttribute("aria-selected", String(active));
  });
  document.querySelectorAll(".tab-panel").forEach((panel) => {
    panel.classList.toggle("active", panel.id === `${name}-view`);
  });
  if (els.subtitle) {
    els.subtitle.textContent = name === "orders"
      ? "Saved orders · five-stage demo tracking"
      : `${menuItems.length} dishes · filter, search and add`;
  }
}

function setView(view) {
  document.body.dataset.view = view;
  document.querySelectorAll("button[data-view]").forEach((button) => {
    button.classList.toggle("active", button.dataset.view === view);
  });
  if (view === "menu" || view === "orders") {
    setTab(view);
  }
  if (view !== "menu") closeCart();
}

function openCart() {
  els.cartDrawer?.classList.add("open");
  els.cartDrawer?.setAttribute("aria-hidden", "false");
  els.cartOverlay?.classList.remove("hidden");
}

function closeCart() {
  els.cartDrawer?.classList.remove("open");
  els.cartDrawer?.setAttribute("aria-hidden", "true");
  els.cartOverlay?.classList.add("hidden");
}

function openDetail(itemOrId) {
  if (!els.detailContent) return;
  const item = typeof itemOrId === "string"
    ? [...allMenuItems, ...menuItems].find((entry) => entry.id === itemOrId)
    : itemOrId;
  if (!item) {
    toast("That dish is no longer on the menu.");
    return;
  }
  const vegText = item.vegetarian ? "Vegetarian" : "Non-vegetarian";
  els.detailContent.innerHTML = `
    <img class="detail-hero" src="${escapeHtml(item.imageUrl || "/images/fallback.svg")}"
         alt="${escapeHtml(item.name)}"
         onerror="this.onerror=null;this.src='/images/fallback.svg'" />
    <h2>${escapeHtml(item.name)}</h2>
    <p>${escapeHtml(item.description)}</p>
    <div class="detail-pills">
      <span>${escapeHtml(item.category || item.kind)}</span>
      <span class="${item.vegetarian ? "veg-text" : "nonveg-text"}">${vegText}</span>
      <span>★ ${Number(item.rating || 0).toFixed(1)} rating</span>
      <span>⏱ ${item.prepMinutes} min</span>
      ${item.kind === "FOOD" && item.spiceLevel ? `<span>${spiceLabel(item.spiceLevel)}</span>` : ""}
      ${item.kind === "BEVERAGE" ? `<span>${item.volumeMl} ml · ${item.hot ? "Hot" : "Iced"}</span>` : ""}
    </div>
    <div class="detail-foot">
      <strong class="detail-price">${money(item.price)}</strong>
      <div class="dish-buttons">
        <button class="light-btn" type="button" data-detail-ask>Ask the bot</button>
        <button class="add-btn" type="button" data-detail-add ${item.available ? "" : "disabled"}>
          ${item.available ? "Add to cart" : "Sold out"}
        </button>
      </div>
    </div>`;
  els.detailContent.querySelector("[data-detail-add]")?.addEventListener("click", () => {
    addFromMenu(item.id, null);
    closeDetail();
  });
  els.detailContent.querySelector("[data-detail-ask]")?.addEventListener("click", () => {
    closeDetail();
    setView("chat");
    sendMessage(`add ${item.name}`);
  });
  openModal(els.detailModal, els.detailOverlay);
}

function closeDetail() {
  closeModal(els.detailModal, els.detailOverlay);
}

function openCheckout() {
  if (!cartState || cartState.itemCount === 0) {
    toast("Add something to your cart first.");
    return;
  }
  closeCart();
  if (els.checkoutForm) {
    els.checkoutForm.querySelector("#checkout-coupon").value = cartState.discountCode || "";
  }
  openModal(els.checkoutModal, els.checkoutOverlay);
  document.getElementById("checkout-name")?.focus();
}

function closeCheckout() {
  closeModal(els.checkoutModal, els.checkoutOverlay);
}

function setupNavigation() {
  document.querySelectorAll("button[data-view]").forEach((button) => {
    button.addEventListener("click", () => setView(button.dataset.view));
  });
  document.querySelectorAll("[data-tab]").forEach((tab) => {
    tab.addEventListener("click", () => setTab(tab.dataset.tab));
  });
  document.getElementById("cart-toggle")?.addEventListener("click", openCart);
  document.querySelectorAll("[data-open-cart]").forEach((button) => {
    button.addEventListener("click", openCart);
  });
  document.getElementById("close-cart")?.addEventListener("click", closeCart);
  els.cartOverlay?.addEventListener("click", closeCart);
  document.querySelectorAll("[data-close-detail]").forEach((element) => {
    element.addEventListener("click", closeDetail);
  });
  document.querySelectorAll("[data-close-checkout]").forEach((element) => {
    element.addEventListener("click", closeCheckout);
  });
  document.getElementById("refresh-orders")?.addEventListener("click", () => loadOrders(true));
  document.getElementById("reset-chat")?.addEventListener("click", () => {
    localStorage.removeItem(SESSION_KEY);
    window.location.reload();
  });
  document.querySelectorAll("[data-suggest]").forEach((button) => {
    button.addEventListener("click", () => {
      setView("chat");
      sendMessage(button.dataset.suggest);
    });
  });
  document.addEventListener("keydown", (event) => {
    if (event.key !== "Escape") return;
    closeDetail();
    closeCheckout();
    closeCart();
  });
}

/* ------------------------------------------------------------------ */
/* Menu                                                                 */
/* ------------------------------------------------------------------ */

async function refreshMenu() {
  const filters = {
    q: els.search?.value || "",
    category: activeCategory,
    veg: els.veg?.checked || false,
    sort: els.sort?.value || "featured",
  };
  try {
    menuItems = await api.menu(filters);
    renderMenu(els.menuGrid, menuItems, { onAdd: addFromMenu, onDetail: openDetail });
    if (els.subtitle) {
      els.subtitle.textContent = `${menuItems.length} dishes · ${activeCategory}`
        + (filters.veg ? " · veg only" : "");
    }
  } catch (error) {
    toast(error.message);
  }
}

function setupFilters() {
  els.search?.addEventListener("input", () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(refreshMenu, 220);
  });
  els.veg?.addEventListener("change", refreshMenu);
  els.sort?.addEventListener("change", refreshMenu);
  const selectCategory = (category) => {
    activeCategory = category;
    renderCategories(els.categories, categories, activeCategory, selectCategory);
    refreshMenu();
  };
  renderCategories(els.categories, categories, activeCategory, selectCategory);
}

/* ------------------------------------------------------------------ */
/* Cart                                                                 */
/* ------------------------------------------------------------------ */

function applyCart(cart) {
  if (!cart) return;
  cartState = cart;
  renderCart(
    { linesEl: els.cartLines, footerEl: els.cartFooter, countEls: els.cartCounts },
    cart,
    {
      onIncrease: (itemId) => changeQuantity(itemId, 1),
      onDecrease: (itemId) => changeQuantity(itemId, -1),
      onRemove: removeItem,
      onCheckout: openCheckout,
      onBrowse: () => {
        closeCart();
        setView("menu");
      },
    }
  );
}

async function changeQuantity(itemId, delta) {
  const line = cartState.lines.find((entry) => entry.itemId === itemId);
  if (!line) return;
  const next = line.quantity + delta;
  try {
    const cart = next <= 0
      ? await api.removeFromCart(sessionId, itemId)
      : await api.updateCart(sessionId, itemId, next);
    applyCart(cart);
  } catch (error) {
    toast(error.message);
  }
}

async function removeItem(itemId) {
  try {
    applyCart(await api.removeFromCart(sessionId, itemId));
  } catch (error) {
    toast(error.message);
  }
}

async function addFromMenu(itemId, button) {
  if (button) {
    button.disabled = true;
    button.classList.add("busy");
  }
  try {
    const cart = await api.addToCart(sessionId, itemId, 1);
    applyCart(cart);
    const item = [...allMenuItems, ...menuItems].find((entry) => entry.id === itemId);
    toast(`${item ? item.name : "Item"} added to cart`, "success");
  } catch (error) {
    toast(error.message);
  } finally {
    if (button) {
      button.classList.remove("busy");
      button.disabled = false;
    }
  }
}

/* ------------------------------------------------------------------ */
/* Chat                                                                 */
/* ------------------------------------------------------------------ */

async function sendMessage(text) {
  const value = String(text || "").trim();
  if (!value) return;

  chat.addMessage(value, "user");
  chat.setSuggestions([]);
  chat.showTyping();

  try {
    const [response] = await Promise.all([
      api.chat(sessionId, value),
      new Promise((resolve) => setTimeout(resolve, 280)),
    ]);

    chat.hideTyping();
    chat.addMessage(response.reply, "bot");
    chat.setSuggestions(response.suggestions || []);
    applyCart(response.cart);

    if (response.items) {
      menuItems = response.items;
      renderMenu(els.menuGrid, menuItems, { onAdd: addFromMenu, onDetail: openDetail });
      if (els.subtitle) els.subtitle.textContent = `Chat results · ${menuItems.length} dishes`;
    }
    if (response.order) {
      renderOrderCard(response.order);
      loadOrders(false);
    }
    if (Array.isArray(response.orders) && response.orders.length > 0) {
      response.orders.forEach((order) => renderOrderCard(order));
    }
  } catch (error) {
    chat.hideTyping();
    chat.addMessage(`Sorry — ${error.message}`, "bot");
    toast(error.message);
  }
}

/* ------------------------------------------------------------------ */
/* Orders + five-stage simulated tracking                                */
/* ------------------------------------------------------------------ */

function orderCardHtml(order) {
  const cancelled = order.status === "CANCELLED";
  const current = Math.max(1, Math.min(5, Number(order.step) || 1));

  const tracker = cancelled
    ? '<div class="cancelled-note">This order was cancelled.</div>'
    : `<div class="tracker">${STAGES.map((label, index) => {
        const state = index + 1 < current ? "done" : index + 1 === current ? "active" : "";
        return `<div class="step ${state}">
                  <span class="step-dot"></span>
                  <span>${escapeHtml(label)}</span>
                </div>`;
      }).join("")}</div>`;

  const items = (order.lines || []).map((line) => `
    <li>
      <span>${line.quantity} × ${escapeHtml(line.name)}</span>
      <span>${money(line.lineTotal)}</span>
    </li>`).join("");

  const active = !cancelled && order.status !== "DELIVERED";
  const actions = `
    <div class="order-actions">
      <button type="button" class="ghost-btn" data-refresh>Refresh status</button>
      ${active ? '<button type="button" class="ghost-btn" data-advance>Advance (demo)</button>' : ""}
      ${active ? '<button type="button" class="ghost-btn" data-cancel>Cancel</button>' : ""}
    </div>`;

  return `
    <article class="order-card" data-order-card="${escapeHtml(order.id)}">
      <div class="order-head">
        <div>
          <span class="order-label">${escapeHtml(order.statusLabel)}</span>
          <strong>${escapeHtml(order.id)}</strong>
        </div>
        <span class="order-total">${money(order.total)}</span>
      </div>
      ${tracker}
      ${cancelled ? "" : '<p class="simulated-note">Simulated progress · not live GPS tracking</p>'}
      <ul class="order-items">${items}</ul>
      <p class="order-meta">${formatDate(order.placedAt)} · ${order.itemCount} item${order.itemCount === 1 ? "" : "s"}</p>
      ${actions}
    </article>`;
}

function bindOrderActions(card, order) {
  if (!card) return;
  card.querySelector("[data-refresh]")?.addEventListener("click", () => refreshOrder(order.id, card));
  card.querySelector("[data-advance]")?.addEventListener("click", () => advanceOrder(order.id, card));
  card.querySelector("[data-cancel]")?.addEventListener("click", () => cancelOrder(order.id, card));
}

function renderOrderCard(order, container = null) {
  const template = document.createElement("div");
  template.innerHTML = orderCardHtml(order);
  const fresh = template.firstElementChild;
  let card;

  if (!container) {
    chat.addHtml(orderCardHtml(order), "bot");
    card = els.messages.lastElementChild.querySelector(".order-card");
  } else if (container.classList.contains("order-card")) {
    container.replaceWith(fresh);
    card = fresh;
  } else {
    const bubble = container.querySelector(".bubble") || container;
    bubble.replaceChildren(fresh);
    card = fresh;
  }

  bindOrderActions(card, order);
  return card;
}

function createOrderCardElement(order) {
  const wrapper = document.createElement("div");
  wrapper.innerHTML = orderCardHtml(order);
  const card = wrapper.firstElementChild;
  bindOrderActions(card, order);
  return card;
}

async function refreshOrder(orderId, card) {
  try {
    // Both order endpoints are exercised: compact status + full order view.
    const status = await api.status(orderId);
    const order = await api.order(orderId);
    renderOrderCard(order, card);
    toast(`${status.statusLabel} · step ${status.step}/${status.totalSteps}`, "success");
  } catch (error) {
    toast(error.message);
  }
}

async function advanceOrder(orderId, card) {
  try {
    const order = await api.advanceOrder(orderId);
    renderOrderCard(order, card);
    toast(`Status: ${order.statusLabel}`, "success");
    loadOrders(false);
  } catch (error) {
    toast(error.message);
  }
}

async function cancelOrder(orderId, card) {
  try {
    const order = await api.cancelOrder(orderId);
    renderOrderCard(order, card);
    toast("Order cancelled", "success");
    loadOrders(false);
  } catch (error) {
    toast(error.message);
  }
}

async function loadOrders(announce = false) {
  if (!els.ordersList) return;
  try {
    const orders = await api.orders(sessionId);
    if (orders.length === 0) {
      els.ordersList.innerHTML = `
        <div class="empty-state grid-empty">
          <div class="empty-icon" aria-hidden="true">📦</div>
          <h3>No orders yet</h3>
          <p>Checkout once and your order will appear here — even after a restart.</p>
        </div>`;
      return;
    }
    els.ordersList.replaceChildren(...orders.map(createOrderCardElement));
    if (announce) toast(`Loaded ${orders.length} order${orders.length === 1 ? "" : "s"}`, "success");
  } catch (error) {
    els.ordersList.innerHTML = `<div class="empty-state"><p>${escapeHtml(error.message)}</p></div>`;
  }
}

/* ------------------------------------------------------------------ */
/* Checkout                                                             */
/* ------------------------------------------------------------------ */

function setupCheckout() {
  els.checkoutForm?.addEventListener("submit", async (event) => {
    event.preventDefault();
    const data = new FormData(els.checkoutForm);
    const coupon = String(data.get("coupon") || "").trim();
    const payload = {
      sessionId,
      name: String(data.get("name") || "").trim(),
      phone: String(data.get("phone") || "").trim(),
      address: String(data.get("address") || "").trim(),
      discountCode: coupon || null,
    };
    const submit = document.getElementById("checkout-submit");
    if (submit) submit.disabled = true;
    try {
      const order = await api.placeOrder(payload);
      closeCheckout();
      applyCart(await api.cart(sessionId));
      renderOrderCard(order);
      chat.addMessage(`Order ${order.id} placed — ask me “track ${order.id}” for the simulated timeline.`, "bot");
      await loadOrders(false);
      toast(`Order ${order.id} confirmed`, "success");
      els.checkoutForm.reset();
    } catch (error) {
      toast(error.message);
    } finally {
      if (submit) submit.disabled = false;
    }
  });
}

/* ------------------------------------------------------------------ */
/* Boot                                                                 */
/* ------------------------------------------------------------------ */

async function init() {
  setupNavigation();
  setupCheckout();
  renderMenuSkeleton(els.menuGrid);

  chat.addMessage(
    "Welcome to Spice Route! I can show all 25 dishes, find biryani, recommend vegetarian food, "
      + "build your cart, apply a coupon and place an order.\n\nWhat are you craving today?",
    "bot"
  );
  chat.setSuggestions([
    "Show menu", "Show biryani", "Recommend vegetarian food", "View cart", "Order history",
  ]);

  try {
    allMenuItems = await api.menu();
    categories = [...new Set(allMenuItems.map((item) => item.category).filter(Boolean))].sort();
    setupFilters();
    menuItems = allMenuItems;
    renderMenu(els.menuGrid, menuItems, { onAdd: addFromMenu, onDetail: openDetail });
    if (els.subtitle) els.subtitle.textContent = `${menuItems.length} dishes · filter, search and add`;

    const cart = await api.cart(sessionId);
    applyCart(cart);
    await loadOrders(false);
  } catch (error) {
    toast("Could not reach the kitchen. Is the server running?");
    chat.addMessage(
      "I couldn't load the menu. Please make sure the server is running, then refresh the page.",
      "bot"
    );
  }
}

init();
