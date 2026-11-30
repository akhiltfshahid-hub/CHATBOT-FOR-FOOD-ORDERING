import { escapeHtml, money } from "./ui.js";

/**
 * Renders the cart drawer from the server's cart snapshot.
 * Every mutation round-trips to the Java backend; the browser never edits prices.
 */
export function renderCart({ linesEl, footerEl, countEls }, cart, handlers = {}) {
  const count = cart ? cart.itemCount : 0;
  countEls.forEach((element) => {
    element.textContent = count;
    element.classList.toggle("has-items", count > 0);
  });

  if (!linesEl || !footerEl) return;

  if (!cart || !cart.lines || cart.lines.length === 0) {
    linesEl.innerHTML = `
      <div class="empty-state">
        <div class="empty-icon" aria-hidden="true">🛒</div>
        <h3>Your cart is empty</h3>
        <p>Add a dish from the menu, or tell the bot what you're craving.</p>
        <button class="primary-btn" type="button" data-browse>Browse menu</button>
      </div>`;
    footerEl.innerHTML = "";
    linesEl.querySelector("[data-browse]")?.addEventListener("click", handlers.onBrowse);
    return;
  }

  linesEl.innerHTML = cart.lines.map((line) => `
    <div class="cart-line">
      <div class="cart-line-head">
        <div>
          <strong>${escapeHtml(line.name)}</strong>
          <small>${money(line.unitPrice)} each</small>
        </div>
        <button class="icon-btn" type="button" data-remove="${escapeHtml(line.itemId)}"
                aria-label="Remove ${escapeHtml(line.name)}">✕</button>
      </div>
      <div class="cart-line-foot">
        <div class="stepper">
          <button type="button" data-dec="${escapeHtml(line.itemId)}" aria-label="Decrease quantity">−</button>
          <span>${line.quantity}</span>
          <button type="button" data-inc="${escapeHtml(line.itemId)}" aria-label="Increase quantity">+</button>
        </div>
        <strong>${money(line.lineTotal)}</strong>
      </div>
    </div>`).join("");

  footerEl.innerHTML = `
    <div class="bill-row"><span>Subtotal</span><strong>${money(cart.subtotal)}</strong></div>
    ${cart.discountCode
      ? `<div class="bill-row coupon-row"><span>Coupon ready</span><strong>${escapeHtml(cart.discountCode)}</strong></div>`
      : ""}
    <button class="primary-btn wide" type="button" data-checkout>
      Checkout <span aria-hidden="true">→</span>
    </button>
    <p class="fine-print">Coupons: WELCOME10 · STUDENT15 · FEAST20. The final discount is calculated by the server.</p>`;

  linesEl.querySelectorAll("[data-inc]").forEach((button) => {
    button.addEventListener("click", () => handlers.onIncrease?.(button.dataset.inc));
  });
  linesEl.querySelectorAll("[data-dec]").forEach((button) => {
    button.addEventListener("click", () => handlers.onDecrease?.(button.dataset.dec));
  });
  linesEl.querySelectorAll("[data-remove]").forEach((button) => {
    button.addEventListener("click", () => handlers.onRemove?.(button.dataset.remove));
  });
  footerEl.querySelector("[data-checkout]")?.addEventListener("click", handlers.onCheckout);
}
