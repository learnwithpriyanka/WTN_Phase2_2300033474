# Capstone Frontend - React + Vite

Login/Register (JWT), Dashboard, Student CRUD + search, Course management and
Marks management pages. All API calls go through the API Gateway
(`http://localhost:8080`, override with `VITE_API_BASE`). The JWT token is
stored in localStorage and sent as `Authorization: Bearer <token>`.
Loading and error states are shown on every page. If the backend is not
running, the UI falls back to demo data so it can still be demonstrated.

## Run
```bash
npm install
npm run dev     # http://localhost:5173
npm run build   # production build
```
