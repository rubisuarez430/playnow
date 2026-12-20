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

/**
 * Public reference to a user ({ userId, fullName }) embedded in products, bids and auctions.
 * Public endpoints never return emails or other personal data.
 */
export const mapUserRef = ref => {
  if (!ref) return null;
  const [firstName, ...rest] = (ref.fullName || '').split(' ');
  return { id: ref.userId, firstName, lastName: rest.join(' '), public: true };
};

export const mapProduct = p => ({
  id: p.productId, name: p.name, description: p.description, startingPrice: Number(p.startingPrice),
  category: p.category || 'other', imageUrl: p.imageUrl, sellerId: p.seller?.userId, seller: mapUserRef(p.seller)
});

export const mapAuction = a => ({
  id: a.auctionId, productId: a.product?.productId, start: toMillis(a.startDate), end: toMillis(a.endDate),
  minIncrement: Number(a.minIncrement), currentPrice: Number(a.currentPrice), status: a.status,
  winnerId: a.winner ? a.winner.userId : null, winner: mapUserRef(a.winner)
});

export const mapBid = b => ({
  id: b.bidId, auctionId: b.auctionId, userId: b.user?.userId, user: mapUserRef(b.user),
  amount: Number(b.amount), date: toMillis(b.createdAt)
});

export const mapNotification = n => ({
  id: n.notificationId, userId: n.userId, type: n.type, message: n.message, date: toMillis(n.createdAt), read: n.read
});

export const mapSuggestion = s => ({ userId: s.userId, productId: s.productId, reason: s.reason });

/**
 * List of known users: the full list for administrators, or the public
 * references found in products, auctions and bids for everybody else.
 */
export function collectUsers(fullList, products, auctions, bids, sessionUser) {
  const byId = new Map();
  [...products.map(p => p.seller), ...auctions.map(a => a.winner), ...bids.map(b => b.user)]
    .filter(Boolean)
    .forEach(ref => byId.set(ref.id, ref));
  fullList.forEach(u => byId.set(u.id, u));
  if (sessionUser) byId.set(sessionUser.id, sessionUser);
  return [...byId.values()];
}

/** Date picked in the browser -> Colombia time in the format expected by the API (yyyy-MM-ddTHH:mm:ss) */
export const toApiDate = datetimeLocalValue =>
  new Date(datetimeLocalValue).toLocaleString('sv-SE', { timeZone: SERVER_TIME_ZONE }).replace(' ', 'T');
