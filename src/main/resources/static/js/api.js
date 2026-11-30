/**
 * Thin fetch wrapper for the Java backend.
 * Every endpoint lives under /api and speaks JSON; no framework is used.
 */

async function request(path, options = {}) {
  const response = await fetch(path, {
    headers: { "Content-Type": "application/json" },
    ...options,
  });

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }

  if (!response.ok) {
    const message = (data && data.message) || `Request failed (${response.status})`;
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }
  return data;
}

const encode = encodeURIComponent;

export const api = {
  menu(filters = {}) {
    const params = new URLSearchParams();
    if (filters.q) params.set("q", filters.q);
    if (filters.category && filters.category !== "All") params.set("category", filters.category);
    if (filters.veg) params.set("veg", "true");
    if (filters.sort && filters.sort !== "featured") params.set("sort", filters.sort);
    const suffix = params.toString();
    return request(`/api/menu${suffix ? `?${suffix}` : ""}`);
  },

  cart: (sessionId) => request(`/api/cart?sessionId=${encode(sessionId)}`),

  chat: (sessionId, message) =>
    request("/api/chat", {
      method: "POST",
      body: JSON.stringify({ sessionId, message }),
    }),

  addToCart: (sessionId, itemId, quantity = 1) =>
    request("/api/cart", {
      method: "POST",
      body: JSON.stringify({ sessionId, itemId, quantity }),
    }),

  updateCart: (sessionId, itemId, quantity) =>
    request("/api/cart", {
      method: "PATCH",
      body: JSON.stringify({ sessionId, itemId, quantity }),
    }),

  removeFromCart: (sessionId, itemId) =>
    request(`/api/cart?sessionId=${encode(sessionId)}&itemId=${encode(itemId)}`, {
      method: "DELETE",
    }),

  orders: (sessionId) => request(`/api/orders?sessionId=${encode(sessionId)}`),

  order: (orderId) => request(`/api/orders/${encode(orderId)}`),

  status: (orderId) => request(`/api/orders/${encode(orderId)}/status`),

  setStatus: (orderId, status) =>
    request(`/api/orders/${encode(orderId)}/status`, {
      method: "POST",
      body: JSON.stringify({ status }),
    }),

  placeOrder: (payload) =>
    request("/api/orders", {
      method: "POST",
      body: JSON.stringify(payload),
    }),

  advanceOrder: (orderId) =>
    request(`/api/orders/${encode(orderId)}/advance`, {
      method: "POST",
      body: "{}",
    }),

  cancelOrder: (orderId) =>
    request(`/api/orders/${encode(orderId)}/cancel`, {
      method: "POST",
      body: "{}",
    }),
};
