# PlayNow REST API

Base URL: `/api` (local: `http://localhost:8082/api`). All bodies are JSON. Dates use the format `yyyy-MM-ddTHH:mm:ss` (Colombia time).
Interactive documentation (Swagger UI): `/docs/`; specification: `/docs/openapi.yaml`.

## Authentication

Login and registration return a token. Send it in every request that needs a session:

```
Authorization: Bearer <token>
```

Access levels: **public** (no token), **session** (any logged-in user) and **admin**. The user who acts (seller, bidder) is always taken from the token.

| Method | Route | Access | Body / response |
|---|---|---|---|
| POST | `/auth/register` | public | `firstName, lastName, email, password, birthDate` → 201 `{ success, message, token, expiresAt, user }` |
| POST | `/auth/login` | public | `email, password` → 200 `{ success, message, token, expiresAt, user }` |
| GET | `/auth/me` | session | Current user |

## Error format

```json
{ "timestamp": "2026-12-19T10:00:00", "status": 400, "error": "Bad Request",
  "message": "La puja debe ser igual o mayor a $910.000.", "fields": { "amount": "..." } }
```

| Status | When |
|---|---|
| 400 | Invalid data or business rule broken |
| 401 | Missing, invalid or expired token; wrong email or password |
| 403 | Blocked user, or action not allowed for this user or role |
| 404 | Resource not found |
| 409 | Email already registered, product with an active auction, or data changed at the same time |
| 429 | Too many failed logins (locked for 15 minutes) |

## Pagination

List endpoints accept optional `page` (from 0) and `size` (1–100). The total number of items always comes in the header `X-Total-Count`.

## Users, notifications and suggestions

| Method | Route | Access | Description |
|---|---|---|---|
| GET | `/users` | admin | List users |
| GET | `/users/{id}` | own / admin | User detail |
| PUT | `/users/{id}` | own / admin | Update `firstName, lastName` |
| PATCH | `/users/{id}/block` | admin | Block / unblock |
| GET | `/users/{id}/notifications` | own | Notifications, newest first |
| PATCH | `/users/{id}/notifications/read` | own | Mark all as read → `{ "updated": n }` |
| PATCH | `/notifications/{id}/read` | own | Mark one as read |
| GET | `/users/{id}/suggestions` | own | AI product suggestions |

User response: `userId, firstName, lastName, email, birthDate, role (admin|client), blocked, createdAt`.
Products, auctions and bids only embed `{ userId, fullName }`.

## Products

| Method | Route | Access | Description |
|---|---|---|---|
| GET | `/products?search=&page=&size=` | public | List (optional name search) |
| GET | `/products/{id}` | public | Detail |
| POST | `/products` | client | Create: `name, description, startingPrice, category?, imageUrl?` |
| PUT | `/products/{id}` | owner / admin | Update |
| DELETE | `/products/{id}` | owner / admin | Logical delete (204); not allowed with an active auction |
| POST | `/products/{id}/image` | owner / admin | Upload photo (multipart, part `image`; JPG, PNG or WEBP up to 2 MB) |
| GET | `/products/{id}/image` | public | Photo |

Categories: `sports, technology, collectibles, home, fashion, art, other`.

## Auctions and bids

| Method | Route | Access | Description |
|---|---|---|---|
| GET | `/auctions?status=active\|finished\|all&search=&page=&size=` | public | List |
| GET | `/auctions/{id}` | public | Detail |
| GET | `/auctions/stream` | public | Live events (Server-Sent Events): `auction` `{ auctionId, type: CREATED\|BID\|FINISHED }` |
| POST | `/auctions` | owner of the product | Create: `productId, startDate, endDate, minIncrement` (1 hour to 30 days) |
| POST | `/auctions/{id}/close` | admin | Close now and declare the winner |
| GET | `/auctions/{id}/bids` | public | Bids of an auction, highest first |
| POST | `/auctions/{id}/bids` | client | Place a bid: `amount` (≥ current price + minimum increment) |
| GET | `/bids` | public | All bids |

Auction response: `auctionId, product, startDate, endDate, minIncrement, currentPrice, minimumBid, status (active|finished), open, winner`.

A bid notifies the outbid user (`outbid`) and the seller (`new_bid`). When an auction ends, the winner receives `auction_won` and the seller `auction_finished`.

## Administration, figures and health

| Method | Route | Access | Description |
|---|---|---|---|
| GET | `/audit?table=users\|products\|auctions\|bids&limit=&page=` | admin | Changes recorded by the triggers (limit 1–500, total in `X-Total-Count`) |
| GET | `/admin/auction-summary` | admin | One row per auction: bids, highest bid, seller, winner |
| GET | `/stats` | public | `{ activeAuctions, users, bids }` |
| GET | `/health` | public | `{ "status": "UP", "database": "UP" }` (503 when the database does not answer) |

Audit entry: `auditId, tableName, operation (INSERT|UPDATE|DELETE), recordId, oldData, newData, dbUser, appUserId, source, changedAt`.
