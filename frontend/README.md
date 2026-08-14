# ByteBattalion Hackathon — Frontend

React 18 + TypeScript + Vite client for the `hackathon-backend` Spring Boot API.

## Run

```bash
npm install
npm run dev        # http://localhost:5173
```

Configure `.env` (copied from `.env.example`):

```
VITE_API_BASE_URL=http://localhost:8080
VITE_USE_PROXY=false     # true => call /api through the Vite proxy, no CORS
```

## Structure

- `src/api/client.ts` — axios instance, JWT header, 401 auto sign-out, `ApiResponse<T>` unwrapping,
  readable CORS/network errors.
- `src/api/services.ts` — every backend endpoint: auth, problems, teams, submissions, judges,
  scores, events, leaderboard, admin dashboard, analytics, notifications.
- `src/types.ts` — TypeScript mirrors of all DTOs and enums.
- `src/context/AuthContext.tsx` — session state via `/api/auth/me`.
- `src/components/ProtectedRoute.tsx` — role guards (PARTICIPANT, TEAM_LEAD, JUDGE, ADMIN).
- `src/pages/*` — login, register, overview, problems, teams, team detail, submission, judging,
  leaderboard, events, notifications, admin.
- `backend-cors/CorsConfig.java` — updated CORS config for the backend + instructions.

## Build

```bash
npm run build      # outputs dist/
```


## UI Refresh
This version keeps the existing API integration, routes, authentication, and role-based navigation, while refreshing the visual layer:
- Modern navy / violet / cyan color system
- Glassmorphism-style cards and sidebar
- Subtle hover, fade-up, floating-logo and glow animations
- Improved forms, buttons, tables, badges and responsive mobile layout
- Refreshed sign-in experience
- No new runtime UI dependency was added

Run:
```bash
npm install
npm run dev
```
