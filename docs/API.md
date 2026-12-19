# PlayNow REST API

Base URL: `/api` (local: `http://localhost:8082/api`). All bodies are JSON. Dates use the format `yyyy-MM-ddTHH:mm:ss` (Colombia time).

## Error format

```json
{ "timestamp": "2026-12-19T10:00:00", "status": 400, "error": "Bad Request",
  "message": "La puja debe ser igual o mayor a $910.000.", "fields": { "amount": "..." } }
```

| Status | When |
|---|---|
| 400 | Invalid data or business rule broken |
| 401 | Wrong email or password |
| 403 | Blocked user |
| 404 | Resource not found |
| 409 | Email already registered / product with an active auction |

## Authentication

| Method | Route | Body | Response |
|---|---|---|---|
| POST | `/auth/register` | `firstName, lastName, email, password, birthDate` | 201 user |
| POST | `/auth/login` | `email, password` | 200 `{ success, message, user }` |

## Users, notifications and suggestions

| Method | Route | Description |
|---|---|---|
| GET | `/users` | List users |
| GET | `/users/{id}` | User detail |
| PUT | `/users/{id}` | Update `firstName, lastName` |
| PATCH | `/users/{id}/block` | Block / unblock (administrator) |
| GET | `/users/{id}/notifications` | User notifications, newest first |
| PATCH | `/users/{id}/notifications/read` | Mark all as read → `{ "updated": n }` |
| PATCH | `/notifications/{id}/read` | Mark one as read |
| GET | `/users/{id}/suggestions` | AI product suggestions |

User response: `userId, firstName, lastName, email, birthDate, role (admin|client), blocked, createdAt`.

## Products

| Method | Route | Description |
|---|---|---|
| GET | `/products?search=` | List (optional name search) |
| GET | `/products/{id}` | Detail |
| POST | `/products` | Create: `name, description, startingPrice, category?, imageUrl?, sellerId` |
| PUT | `/products/{id}` | Update |
| DELETE | `/products/{id}` | Delete (204); not allowed with an active auction |

Categories: `sports, technology, collectibles, home, fashion, art, other`.

## Auctions and bids

| Method | Route | Description |
|---|---|---|
| GET | `/auctions?status=active\|finished\|all&search=` | List |
| GET | `/auctions/{id}` | Detail |
| POST | `/auctions` | Create: `productId, startDate, endDate, minIncrement` (duration 1 hour to 30 days) |
| POST | `/auctions/{id}/close` | Close now and declare the winner (administrator) |
| GET | `/auctions/{id}/bids` | Bids of an auction, highest first |
| POST | `/auctions/{id}/bids` | Place a bid: `userId, amount` (≥ current price + minimum increment) |
| GET | `/bids` | All bids |

Auction response: `auctionId, product, startDate, endDate, minIncrement, currentPrice, minimumBid, status (active|finished), open, winner`.

A bid notifies the outbid user (`outbid`) and the seller (`new_bid`). When an auction ends, the winner receives `auction_won` and the seller `auction_finished`.

## Audit log and health

| Method | Route | Description |
|---|---|---|
| GET | `/audit?table=users\|products\|auctions\|bids&limit=100` | Latest changes recorded by the triggers (limit 1–500) |
| GET | `/health` | `{ "status": "UP" }` |

Audit entry: `auditId, tableName, operation (INSERT|UPDATE|DELETE), recordId, oldData, newData, dbUser, changedAt`.
