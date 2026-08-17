# Pet Adoption Platform - Frontend

React + Tailwind CSS SPA with role-based access control.

## Features
- JWT authentication with auth-service
- Role-based dashboards (ADMIN, SHELTER_STAFF, ADOPTER)
- Pet search/filter by species, breed, age
- Real-time data from backend services
- Adoption status tracker with visual stepper
- Printable billing invoices
- 80%+ test coverage

## Tech Stack
- React 18 + Vite
- Tailwind CSS
- React Router v6
- Axios
- Jest + React Testing Library

## Setup
```bash
npm install
npm run dev        # Start dev server on http://localhost:5173
npm test           # Run tests with coverage
npm run build      # Production build
```

## API Integration
All API calls go through the gateway at `http://localhost:8080/api/*`

## Routes
- `/login`, `/register` — Public
- `/dashboard` — Role-specific stats
- `/pets`, `/shelters`, `/adoptions`, `/billing` — CRUD with role-based permissions
