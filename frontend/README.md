## Frontend (минимальный тестовый UI)

Минимальный React‑фронт для ручного тестирования REST API:

- поиск лекарств (`GET /api/v1/medicines`)
- просмотр предложений аптек (`GET /api/v1/offers`)
- создание бронирования (`POST /api/v1/reservations`)

### Запуск

1) Установить зависимости:

```bash
npm install
```

2) Создать `.env` (можно из шаблона):

```bash
copy .env.example .env
```

3) Запустить dev‑сервер:

```bash
npm run dev
```

По умолчанию фронт ожидает API по адресу `VITE_API_BASE` (например, `http://localhost:8080`).

