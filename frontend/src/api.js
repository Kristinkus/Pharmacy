const API_BASE = import.meta.env.VITE_API_BASE || "http://localhost:8080";

async function http(path, options = {}) {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {}),
    },
    ...options,
  });

  const contentType = res.headers.get("content-type") || "";
  const isJson = contentType.includes("application/json");
  const body = isJson ? await res.json().catch(() => null) : await res.text();

  if (!res.ok) {
    const msg =
      (body && body.message) ||
      (typeof body === "string" && body) ||
      `HTTP ${res.status}`;
    const err = new Error(msg);
    err.status = res.status;
    err.body = body;
    throw err;
  }

  return body;
}

export function searchMedicines({ query, page = 0, size = 10, sort = "name,asc" }) {
  const p = new URLSearchParams();
  if (query) p.set("query", query);
  p.set("page", String(page));
  p.set("size", String(size));
  p.set("sort", sort);
  return http(`/api/v1/medicines?${p.toString()}`, { method: "GET" });
}

export function getOffers({ medicineId, city, page = 0, size = 10, sort = "price,asc" }) {
  const p = new URLSearchParams();
  p.set("medicineId", String(medicineId));
  if (city) p.set("city", city);
  p.set("page", String(page));
  p.set("size", String(size));
  p.set("sort", sort);
  return http(`/api/v1/offers?${p.toString()}`, { method: "GET" });
}

export function createReservation({ inventoryItemId, quantity, customerEmail }) {
  return http(`/api/v1/reservations`, {
    method: "POST",
    body: JSON.stringify({ inventoryItemId, quantity, customerEmail }),
  });
}

export function getReservationsByEmail(email) {
  const p = new URLSearchParams();
  p.set("email", email);
  return http(`/api/v1/reservations?${p.toString()}`, { method: "GET" });
}


