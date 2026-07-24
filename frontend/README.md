# Koyala Frontend (Sprint 1)

React + TypeScript + Vite SPA for the Koyala AI Team Discussion Platform.

## Sprint 1 scope

- App shell (Sidebar, Header, routes)
- Dashboard KPIs
- Teams list / create / detail

Agents and Discussions nav items are disabled until later sprints.

## Quick start

```bash
# Backend (repo root)
DB_URL=jdbc:postgresql://localhost:5432/koyala \
DB_USERNAME=koyala \
DB_PASSWORD=koyala \
SPRING_PROFILES_ACTIVE=local \
mvn spring-boot:run

# Frontend
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 — Vite proxies `/api` to `http://localhost:8080`.

## Scripts

| Command | Description |
| --- | --- |
| `npm run dev` | Dev server |
| `npm run build` | Typecheck + production build |
| `npm run preview` | Preview production build |
