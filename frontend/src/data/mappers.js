/* =========================================================
   Converts API JSON responses into the shape used by the
   components (plain ids and dates in milliseconds)
   ========================================================= */

/** "2026-12-18T20:00:00.123456" -> milliseconds (local time) */
export const toMillis = text => (text ? new Date(text.slice(0, 23)).getTime() : null);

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

/** Local date in the format expected by the API (yyyy-MM-ddTHH:mm:ss) */
export const toApiDate = datetimeLocalValue =>
  (datetimeLocalValue.length === 16 ? `${datetimeLocalValue}:00` : datetimeLocalValue);
