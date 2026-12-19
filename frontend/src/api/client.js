/* =========================================================
   HTTP client: every request to the PlayNow REST API
   ========================================================= */

/**
 * API address (VITE_API_URL variable).
 * - Development: http://localhost:8082 (.env.development).
 * - Production: "/" because the app is served by the API server itself (.env.production).
 */
const address = import.meta.env.VITE_API_URL || 'http://localhost:8082';
export const API_URL = address === '/' ? '' : address.replace(/\/$/, '');

/** API error with the HTTP status and the fields that failed validation */
export class ApiError extends Error {
  constructor(message, status, fields) {
    super(message);
    this.status = status;
    this.fields = fields || null;
  }
}

/** Sends a JSON request and returns the parsed response, or throws an ApiError */
async function request(method, path, body) {
  let response;
  try {
    response = await fetch(API_URL + path, {
      method,
      headers: body !== undefined ? { 'Content-Type': 'application/json' } : undefined,
      body: body !== undefined ? JSON.stringify(body) : undefined
    });
  } catch (e) {
    throw new ApiError('No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.', 0);
  }
  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    const fields = data?.fields;
    const detail = fields ? Object.values(fields).join(' ') : '';
    const message = detail && !detail.includes(data?.message) ? detail : (data?.message || 'Ocurrió un error inesperado.');
    throw new ApiError(message, response.status, fields);
  }
  return data;
}

export const api = {
  // Authentication
  login: (email, password) => request('POST', '/api/auth/login', { email, password }),
  register: data => request('POST', '/api/auth/register', data),

  // Users, notifications and suggestions
  users: () => request('GET', '/api/users'),
  updateUser: (id, data) => request('PUT', `/api/users/${id}`, data),
  toggleBlocked: id => request('PATCH', `/api/users/${id}/block`),
  notifications: userId => request('GET', `/api/users/${userId}/notifications`),
  markNotificationRead: id => request('PATCH', `/api/notifications/${id}/read`),
  markAllNotificationsRead: userId => request('PATCH', `/api/users/${userId}/notifications/read`),
  suggestions: userId => request('GET', `/api/users/${userId}/suggestions`),

  // Products
  products: () => request('GET', '/api/products'),
  createProduct: data => request('POST', '/api/products', data),
  deleteProduct: id => request('DELETE', `/api/products/${id}`),

  // Auctions and bids
  auctions: () => request('GET', '/api/auctions?status=all'),
  createAuction: data => request('POST', '/api/auctions', data),
  closeAuction: id => request('POST', `/api/auctions/${id}/close`),
  bids: () => request('GET', '/api/bids'),
  placeBid: (auctionId, userId, amount) => request('POST', `/api/auctions/${auctionId}/bids`, { userId, amount }),

  // Audit log (administrator)
  auditLog: (table = '', limit = 100) =>
    request('GET', `/api/audit?limit=${limit}${table ? `&table=${encodeURIComponent(table)}` : ''}`)
};
