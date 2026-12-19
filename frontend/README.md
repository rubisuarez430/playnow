# PlayNow - Front-end (React)

```bash
npm install
npm run dev      # http://localhost:5173/app/ (expects the API on http://localhost:8082)
npm run build    # production build in dist/
```

## `src/` structure

| Folder | Content |
|---|---|
| `api/` | HTTP client for the REST API (`client.js`) |
| `components/` | Reusable components (AuctionCard, Timer, BidForm, ProtectedRoute...) |
| `pages/` | One page per screen (Home, Login, Dashboard, AdminPanel...) |
| `context/` | Data, session (AuthProvider) and toast contexts |
| `hooks/` | Custom hook `useCountdown` |
| `data/` | API response mappers, categories and session storage |
| `utils/` | Formatting helpers |
| `styles/` | Stylesheet |

The code is written in English; the user interface text is in Spanish.
In production the build is packaged inside the Spring Boot JAR and served under `/app/`.
