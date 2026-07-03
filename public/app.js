const state = {
  farmers: [],
  fields: [],
  listings: [],
  recommendations: [],
};

const $ = (selector) => document.querySelector(selector);
const emptyTemplate = () => $("#empty-template").content.cloneNode(true);

document.addEventListener("DOMContentLoaded", async () => {
  wireTabs();
  wireForms();
  wireFilters();
  await refreshAll();
});

function wireTabs() {
  document.querySelectorAll(".tab").forEach((button) => {
    button.addEventListener("click", () => {
      document.querySelectorAll(".tab").forEach((item) => item.classList.remove("active"));
      document.querySelectorAll(".view").forEach((item) => item.classList.remove("active"));
      button.classList.add("active");
      $(`#${button.dataset.tab}`).classList.add("active");
    });
  });
}

function wireForms() {
  $("#farmer-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    const body = formJson(event.currentTarget);
    body.organic = Boolean(body.organic);
    await postJson("/api/farmers", body);
    event.currentTarget.reset();
    await refreshAll();
  });

  $("#field-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    await postJson("/api/fields", formJson(event.currentTarget));
    event.currentTarget.reset();
    await refreshAll();
  });

  $("#listing-form").addEventListener("submit", async (event) => {
    event.preventDefault();
    await postJson("/api/listings", formJson(event.currentTarget));
    event.currentTarget.reset();
    await refreshAll();
  });
}

function wireFilters() {
  ["dashboard-region", "farmer-search", "field-region", "market-product", "market-price", "weather-region"]
    .forEach((id) => $(`#${id}`).addEventListener("input", renderAll));
}

async function refreshAll() {
  await checkHealth();
  const [summary, farmers, fields, listings, recommendations] = await Promise.all([
    getJson("/api/summary"),
    getJson("/api/farmers"),
    getJson("/api/fields"),
    getJson("/api/listings"),
    getJson("/api/weather/recommendations"),
  ]);

  state.farmers = farmers;
  state.fields = fields;
  state.listings = listings;
  state.recommendations = recommendations;
  renderStats(summary);
  renderAll();
}

async function checkHealth() {
  try {
    const health = await getJson("/api/health");
    $("#health").textContent = health.status === "UP" ? "API работает" : "API недоступен";
    document.querySelector(".status-dot").classList.toggle("ok", health.status === "UP");
  } catch (error) {
    $("#health").textContent = "API недоступен";
  }
}

function renderAll() {
  renderDashboard();
  renderFarmers();
  renderFields();
  renderMarket();
  renderWeather();
}

function renderStats(summary) {
  $("#stat-farmers").textContent = summary.farmers;
  $("#stat-fields").textContent = summary.fields;
  $("#stat-hectares").textContent = summary.hectares;
  $("#stat-listings").textContent = summary.activeListings;
}

function renderDashboard() {
  const region = $("#dashboard-region").value;
  const listings = state.listings.filter((item) => !region || item.region === region).slice(0, 4);
  const alerts = state.recommendations.filter((item) => !region || item.region === region).slice(0, 3);
  renderInto("#market-preview", listings, marketPreview);
  renderInto("#alert-preview", alerts, alertCard);
}

function renderFarmers() {
  const query = $("#farmer-search").value.toLowerCase();
  const farmers = state.farmers.filter((farmer) => {
    return [farmer.name, farmer.region, farmer.village, farmer.focus]
      .some((value) => value.toLowerCase().includes(query));
  });
  renderInto("#farmer-list", farmers, farmerCard);
}

function renderFields() {
  const region = $("#field-region").value;
  const fields = state.fields.filter((field) => !region || field.region === region);
  const target = $("#field-list");
  target.innerHTML = "";
  if (!fields.length) {
    target.appendChild(emptyTemplate());
    return;
  }
  target.appendChild(row(["Участок", "Фермер", "Регион", "Культура", "Почва"], true));
  fields.forEach((field) => {
    target.appendChild(row([
      `${field.name} · ${field.areaHa} га`,
      field.farmer,
      field.region,
      field.crop,
      field.soilType,
    ]));
  });
}

function renderMarket() {
  const product = $("#market-product").value.toLowerCase();
  const maxPrice = Number($("#market-price").value || Number.MAX_VALUE);
  const listings = state.listings.filter((listing) => {
    return listing.product.toLowerCase().includes(product) && listing.priceKgs <= maxPrice;
  });
  renderInto("#listing-list", listings, marketCard);
}

function renderWeather() {
  const region = $("#weather-region").value;
  const alerts = state.recommendations.filter((item) => !region || item.region === region);
  renderInto("#weather-list", alerts, alertCard);
}

function renderInto(selector, items, renderer) {
  const target = $(selector);
  target.innerHTML = "";
  if (!items.length) {
    target.appendChild(emptyTemplate());
    return;
  }
  items.forEach((item) => target.appendChild(renderer(item)));
}

function farmerCard(farmer) {
  const organic = farmer.organic ? `<span class="tag green">Organic</span>` : `<span class="tag">Стандарт</span>`;
  return html(`
    <article class="item">
      <div class="item-title"><span>${escapeHtml(farmer.name)}</span><span>#${farmer.id}</span></div>
      <div class="tag-row">
        <span class="tag amber">${escapeHtml(farmer.region)}</span>
        <span class="tag">${escapeHtml(farmer.village)}</span>
        ${organic}
      </div>
      <p class="muted">${escapeHtml(farmer.focus)}</p>
      <strong>${escapeHtml(farmer.phone || "Контакт не указан")}</strong>
    </article>
  `);
}

function marketPreview(listing) {
  return html(`
    <article class="item">
      <div class="item-title"><span>${escapeHtml(listing.product)}</span><span>${escapeHtml(listing.region)}</span></div>
      <div class="price">${listing.priceKgs} сом</div>
      <div class="tag-row">
        <span class="tag">${listing.quantityKg} кг</span>
        <span class="tag ${listing.status === "ACTIVE" ? "green" : "amber"}">${escapeHtml(listing.status)}</span>
      </div>
    </article>
  `);
}

function marketCard(listing) {
  return html(`
    <article class="market-card">
      <div>
        <div class="item-title"><span>${escapeHtml(listing.product)}</span><span>#${listing.id}</span></div>
        <p class="muted">${escapeHtml(listing.region)} · фермер #${listing.farmerId}</p>
      </div>
      <div>
        <div class="price">${listing.priceKgs} сом/кг</div>
        <div class="tag-row">
          <span class="tag">${listing.quantityKg} кг</span>
          <span class="tag ${listing.status === "ACTIVE" ? "green" : "amber"}">${escapeHtml(listing.status)}</span>
        </div>
      </div>
    </article>
  `);
}

function alertCard(alert) {
  const level = alert.severity.toLowerCase();
  const tone = level === "high" ? "red" : level === "low" ? "low" : "";
  return html(`
    <article class="alert ${level}">
      <div class="item-title"><span>${escapeHtml(alert.title)}</span><span class="tag ${tone}">${escapeHtml(alert.severity)}</span></div>
      <p class="muted">${escapeHtml(alert.details)}</p>
      <strong>${escapeHtml(alert.action)}</strong>
    </article>
  `);
}

function row(values, header = false) {
  return html(`<div class="row ${header ? "header" : ""}">${values.map((value) => `<span>${escapeHtml(value)}</span>`).join("")}</div>`);
}

function html(markup) {
  const template = document.createElement("template");
  template.innerHTML = markup.trim();
  return template.content.firstElementChild;
}

function formJson(form) {
  const data = new FormData(form);
  const result = {};
  data.forEach((value, key) => {
    result[key] = value;
  });
  form.querySelectorAll("input[type='checkbox']").forEach((input) => {
    result[input.name] = input.checked;
  });
  return result;
}

async function getJson(path) {
  const response = await fetch(path);
  if (!response.ok) {
    throw new Error(`GET ${path} failed: ${response.status}`);
  }
  return response.json();
}

async function postJson(path, body) {
  const response = await fetch(path, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (!response.ok) {
    const payload = await response.json().catch(() => ({ error: response.statusText }));
    alert(payload.error || response.statusText);
    throw new Error(`POST ${path} failed: ${response.status}`);
  }
  return response.json();
}

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}
