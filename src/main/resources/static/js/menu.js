import { escapeHtml, money, spiceLabel } from "./ui.js";

const KIND_LABEL = { FOOD: "Dish", BEVERAGE: "Drink", COMBO: "Combo" };

function imageFor(item) {
  const source = item.imageUrl || "/images/fallback.svg";
  return `<img src="${escapeHtml(source)}" alt="${escapeHtml(item.name)}"
            loading="lazy" onerror="this.onerror=null;this.src='/images/fallback.svg'" />`;
}

function metaFor(item) {
  const parts = [];
  if (item.kind === "FOOD") {
    parts.push(`⏱ ${item.prepMinutes} min`);
    if (item.spiceLevel) parts.push(spiceLabel(item.spiceLevel));
  } else if (item.kind === "BEVERAGE") {
    parts.push(`${item.volumeMl} ml`, item.hot ? "Hot" : "Iced");
  } else if (item.kind === "COMBO") {
    parts.push(`Save ${Math.round(item.discountPercent)}%`);
  } else {
    parts.push(`⏱ ${item.prepMinutes} min`);
  }
  parts.push(`★ ${Number(item.rating || 0).toFixed(1)}`);
  return parts.join(" <span class='dot-sep'>·</span> ");
}

function cardHtml(item) {
  const vegClass = item.vegetarian ? "veg" : "nonveg";
  const vegLabel = item.vegetarian ? "Veg" : "Non-veg";
  return `
    <article class="dish-card ${item.available ? "" : "sold-out"}">
      <div class="dish-photo">
        ${imageFor(item)}
        <span class="veg-badge ${vegClass}" title="${vegLabel}">
          <span class="veg-dot"></span>${vegLabel}
        </span>
        <span class="rating-badge">★ ${Number(item.rating || 0).toFixed(1)}</span>
      </div>
      <div class="dish-body">
        <div class="dish-topline">
          <span class="dish-category">${escapeHtml(item.category || KIND_LABEL[item.kind] || item.kind)}</span>
          <span class="dish-kind">${KIND_LABEL[item.kind] || item.kind}</span>
        </div>
        <h3>${escapeHtml(item.name)}</h3>
        <p class="dish-desc">${escapeHtml(item.description)}</p>
        <div class="dish-meta">${metaFor(item)}</div>
        <div class="dish-foot">
          <strong class="dish-price">${money(item.price)}</strong>
          <div class="dish-buttons">
            <button class="text-btn" type="button" data-detail="${escapeHtml(item.id)}">Details</button>
            <button class="add-btn" type="button" data-add="${escapeHtml(item.id)}"
                    ${item.available ? "" : "disabled"}>
              ${item.available ? "Add" : "Sold out"}
            </button>
          </div>
        </div>
      </div>
    </article>`;
}

export function renderMenu(container, items, { onAdd, onDetail }) {
  if (!container) return;
  if (!items || items.length === 0) {
    container.innerHTML = `
      <div class="empty-state grid-empty">
        <div class="empty-icon" aria-hidden="true">🍽️</div>
        <h3>No dishes matched</h3>
        <p>Try another search or remove a filter.</p>
      </div>`;
    return;
  }

  container.innerHTML = items.map(cardHtml).join("");
  container.querySelectorAll("[data-add]").forEach((button) => {
    button.addEventListener("click", () => onAdd?.(button.dataset.add, button));
  });
  container.querySelectorAll("[data-detail]").forEach((button) => {
    button.addEventListener("click", () => onDetail?.(button.dataset.detail));
  });
}

export function renderCategories(container, categories, active, onSelect) {
  if (!container) return;
  const values = ["All", ...categories];
  container.innerHTML = values.map((name) => `
    <button type="button" class="category-chip ${name === active ? "active" : ""}"
            data-category="${escapeHtml(name)}">${escapeHtml(name)}</button>`).join("");
  container.querySelectorAll("[data-category]").forEach((button) => {
    button.addEventListener("click", () => onSelect?.(button.dataset.category));
  });
}

export function renderMenuSkeleton(container, count = 8) {
  if (!container) return;
  container.innerHTML = Array.from({ length: count }, () => `
    <div class="dish-card skeleton-card">
      <div class="skeleton skeleton-photo"></div>
      <div class="skeleton skeleton-line"></div>
      <div class="skeleton skeleton-line short"></div>
      <div class="skeleton skeleton-line tiny"></div>
    </div>`).join("");
}
