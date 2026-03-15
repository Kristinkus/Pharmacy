import React, { useMemo, useState } from "react";
import { createReservation, getOffers, searchMedicines, getReservationsByEmail } from "../api.js";

function safeText(v) {
  if (v == null) return "";
  if (typeof v === "string") return v;
  try {
    return JSON.stringify(v, null, 2);
  } catch {
    return String(v);
  }
}

export default function App() {
  const [apiBase] = useState(import.meta.env.VITE_API_BASE || "http://localhost:8080");

  const [query, setQuery] = useState("парацетамол");
  const [city, setCity] = useState("Казань");
  const [email, setEmail] = useState("test@example.com");
  const [quantity, setQuantity] = useState(1);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");

  const [medicines, setMedicines] = useState([]);
  const [selectedMedicine, setSelectedMedicine] = useState(null);
  const [offers, setOffers] = useState([]);
  const [selectedOffer, setSelectedOffer] = useState(null);
  const [reservations, setReservations] = useState([]);

  const canReserve = useMemo(() => {
    return selectedOffer && email && quantity > 0;
  }, [selectedOffer, email, quantity]);

  async function onSearch() {
    setLoading(true);
    setError("");
    setOk("");
    setSelectedMedicine(null);
    setOffers([]);
    setSelectedOffer(null);
    try {
      const data = await searchMedicines({ query, page: 0, size: 10, sort: "name,asc" });
      const content = Array.isArray(data) ? data : data?.content || [];
      setMedicines(content);
      setOk(`Найдено: ${content.length}`);
    } catch (e) {
      setError(e.message || String(e));
    } finally {
      setLoading(false);
    }
  }

  async function onLoadOffers(medicine) {
    setLoading(true);
    setError("");
    setOk("");
    setSelectedMedicine(medicine);
    setOffers([]);
    setSelectedOffer(null);
    try {
      const data = await getOffers({
        medicineId: medicine.id,
        city,
        page: 0,
        size: 10,
        sort: "price,asc",
      });
      const content = Array.isArray(data) ? data : data?.content || [];
      setOffers(content);
      setOk(`Предложений: ${content.length}`);
    } catch (e) {
      setError(e.message || String(e));
    } finally {
      setLoading(false);
    }
  }

  async function onReserve() {
    if (!selectedOffer) return;
    setLoading(true);
    setError("");
    setOk("");
    try {
      const data = await createReservation({
        inventoryItemId: selectedOffer.inventoryItemId || selectedOffer.id,
        quantity,
        customerEmail: email,
      });
      setOk(`Бронь создана:\n${safeText(data)}`);
    } catch (e) {
      setError(e.message || String(e));
    } finally {
      setLoading(false);
    }
  }

  async function onLoadReservations() {
    setLoading(true);
    setError("");
    setOk("");
    try {
      const data = await getReservationsByEmail(email);
      setReservations(Array.isArray(data) ? data : []);
      setOk(`Найдено броней: ${Array.isArray(data) ? data.length : 0}`);
    } catch (e) {
      setError(e.message || String(e));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="container">
      <div className="header">
        <div>
          <div className="title">Pharmacy — тестовый фронт</div>
          <div className="subtitle">
            API: <span className="pill">{apiBase}</span>
          </div>
        </div>
        <div className="subtitle">Шаги: поиск → предложения → бронь</div>
      </div>

      <div className="grid">
        <div className="card">
          <div className="row">
            <div style={{ minWidth: 260 }}>
              <label>Поиск лекарства</label>
              <input
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Например: ибупрофен"
              />
            </div>
            <div style={{ minWidth: 220 }}>
              <label>Город</label>
              <input value={city} onChange={(e) => setCity(e.target.value)} placeholder="Казань" />
            </div>
            <div style={{ minWidth: 180 }}>
              <label>&nbsp;</label>
              <button disabled={loading} onClick={onSearch}>
                {loading ? "..." : "Найти"}
              </button>
            </div>
          </div>

          {error ? <div className="error" style={{ marginTop: 12 }}>{error}</div> : null}
          {ok ? <div className="ok" style={{ marginTop: 12 }}>{ok}</div> : null}

          <div className="list">
            {medicines.map((m) => (
              <div className="item" key={m.id}>
                <div className="row" style={{ justifyContent: "space-between" }}>
                  <div>
                    <div className="itemTitle">{m.name}</div>
                    <div className="muted">
                      {m.internationalName ? `${m.internationalName} · ` : ""}
                      {m.dosageForm ? `${m.dosageForm} · ` : ""}
                      {m.manufacturer || ""}
                    </div>
                  </div>
                  <div style={{ flex: "0 0 auto" }}>
                    <button disabled={loading} onClick={() => onLoadOffers(m)}>
                      Цены в аптеках
                    </button>
                  </div>
                </div>
              </div>
            ))}

            {!medicines.length ? <div className="muted small">Нет данных. Нажмите “Найти”.</div> : null}
          </div>
        </div>

        <div className="card">
          <div className="row">
            <div style={{ minWidth: 240 }}>
              <label>Email для бронирования</label>
              <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="test@example.com" />
            </div>
            <div style={{ minWidth: 140 }}>
              <label>Кол-во</label>
              <input
                type="number"
                min="1"
                value={quantity}
                onChange={(e) => setQuantity(Number(e.target.value || 1))}
              />
            </div>
            <div style={{ minWidth: 180 }}>
              <label>&nbsp;</label>
              <button disabled={loading || !canReserve} onClick={onReserve}>
                Забронировать
              </button>
            </div>
          </div>

          <div style={{ marginTop: 10 }} className="muted">
            Выбрано лекарство:{" "}
            <span className="pill">{selectedMedicine ? selectedMedicine.name : "—"}</span>
          </div>

          <div className="list">
            {offers.map((o, idx) => {
              const id = o.inventoryItemId || o.id || idx;
              const isActive = (selectedOffer && (selectedOffer.inventoryItemId || selectedOffer.id)) === (o.inventoryItemId || o.id);
              return (
                <div
                  className="item"
                  key={id}
                  style={{ borderColor: isActive ? "rgba(102, 227, 255, 0.55)" : undefined }}
                >
                  <div className="row" style={{ justifyContent: "space-between" }}>
                    <div>
                      <div className="itemTitle">{o.pharmacyName || o.pharmacy?.name || "Аптека"}</div>
                      <div className="muted">
                        {o.addressLine || o.pharmacy?.addressLine || ""}
                        {(o.city || o.pharmacy?.city) ? ` · ${o.city || o.pharmacy?.city}` : ""}
                      </div>
                      <div className="row" style={{ marginTop: 8 }}>
                        <span className="pill">Цена: {o.price ?? "—"}</span>
                        <span className="pill">Остаток: {o.quantity ?? "—"}</span>
                      </div>
                    </div>
                    <div style={{ flex: "0 0 auto" }}>
                      <button disabled={loading} onClick={() => setSelectedOffer(o)}>
                        {isActive ? "Выбрано" : "Выбрать"}
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}

            {!offers.length ? (
              <div className="muted small">Сначала выберите лекарство и нажмите “Цены в аптеках”.</div>
            ) : null}
          </div>
        </div>

        <div className="card">
          <div className="row" style={{ marginBottom: 8 }}>
            <div style={{ minWidth: 240 }}>
              <label>Email для просмотра броней</label>
              <input value={email} onChange={(e) => setEmail(e.target.value)} placeholder="test@example.com" />
            </div>
            <div style={{ minWidth: 180 }}>
              <label>&nbsp;</label>
              <button disabled={loading} onClick={onLoadReservations}>
                Мои брони
              </button>
            </div>
          </div>
          <div className="list">
            {reservations.map((r) => (
              <div className="item" key={r.id}>
                <div className="row" style={{ justifyContent: "space-between" }}>
                  <div>
                    <div className="itemTitle">Бронь #{r.id}</div>
                    <div className="muted">
                      Статус: {r.status} · Кол-во: {r.quantity}
                    </div>
                    <div className="muted small">Действительна до: {r.reservedUntil}</div>
                  </div>
                </div>
              </div>
            ))}
            {!reservations.length ? (
              <div className="muted small">Пока нет броней для этого email.</div>
            ) : null}
          </div>
        </div>
      </div>

      <div className="muted small" style={{ marginTop: 16 }}>
        Если API ещё не реализовано — фронт покажет ошибку. Как только появятся эндпоинты из README, интерфейс начнёт работать без изменений.
      </div>
    </div>
  );
}

