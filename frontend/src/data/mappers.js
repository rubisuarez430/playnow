/* =========================================================
   Converts API JSON responses into the shape used by the
   components (plain ids and dates in milliseconds)
   ========================================================= */

/** Time zone of the server: every API date is Colombia local time (UTC-5, no daylight saving) */
const SERVER_TIME_ZONE = 'America/Bogota';
const SERVER_OFFSET = '-05:00';

/** "2026-12-18T20:00:00.123456" (Colombia time) -> milliseconds, correct in any browser time zone */
export const toMillis = text => (text ? new Date(`${text.slice(0, 19)}${SERVER_OFFSET}`).getTime() : null);

export const mapUser = u => ({
  id: u.userId, firstName: u.firstName, lastName: u.lastName, email: u.email,
  birthDate: u.birthDate, role: u.role, blocked: u.blocked
});

export const mapProduct = p => ({
  id: p.productId, name: p.name, description: p.description, startingPrice: Number(p.startingPrice),
  category: p.category || 'other', imageUrl: p.imageUrl, sellerId: p.seller?.userId
});

export const mapAuction = a => ({
  id: a.auctionId, productId: a.product?.productId, start: toMillis(a.startDate), end: toMillis(a.endDate),
  minIncrement: Number(a.minIncrement), currentPrice: Number(a.currentPrice), status: a.status,
  winnerId: a.winner ? a.winner.userId : null
});

export const mapBid = b => ({
  id: b.bidId, auctionId: b.auctionId, userId: b.user?.userId, amount: Number(b.amount), date: toMillis(b.createdAt)
});

export const mapNotification = n => ({
  id: n.notificationId, userId: n.userId, type: n.type, message: n.message, date: toMillis(n.createdAt), read: n.read
});

export const mapSuggestion = s => ({ userId: s.userId, productId: s.productId, reason: s.reason });

/** Date picked in the browser -> Colombia time in the format expected by the API (yyyy-MM-ddTHH:mm:ss) */
export const toApiDate = datetimeLocalValue =>
  new Date(datetimeLocalValue).toLocaleString('sv-SE', { timeZone: SERVER_TIME_ZONE }).replace(' ', 'T');
