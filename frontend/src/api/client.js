/* =========================================================
   HTTP client: every request to the PlayNow REST API
   ========================================================= */
import { currentToken } from '../data/session';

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

/** Function called when the server rejects the session (expired or invalid token) */
let onUnauthorized = () => {};
export const setUnauthorizedHandler = handler => { onUnauthorized = handler || (() => {}); };

/** Messages for errors that have their own meaning in the interface */
const STATUS_MESSAGES = {
  401: 'Tu sesión terminó. Inicia sesión de nuevo.',
  403: 'No tienes permiso para realizar esta acción.',
  409: 'Los datos cambiaron mientras hacías la operación. Revisa e inténtalo de nuevo.',
  429: 'Demasiados intentos. Espera unos minutos e inténtalo de nuevo.'
};

/**
 * Sends a request and returns { data, total }, or throws an ApiError.
 * body can be an object (sent as JSON) or FormData (file upload).
 */
async function send(method, path, body) {
  const token = currentToken();
  const headers = {};
  if (token) headers.Authorization = `Bearer ${token}`;
  const isForm = typeof FormData !== 'undefined' && body instanceof FormData;
  if (body !== undefined && !isForm) headers['Content-Type'] = 'application/json';

  let response;
  try {
    response = await fetch(API_URL + path, {
      method,
      headers,
      body: body === undefined ? undefined : (isForm ? body : JSON.stringify(body))
    });
  } catch (e) {
    throw new ApiError('No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.', 0);
  }

  const totalHeader = response.headers.get('X-Total-Count');
  const total = totalHeader === null ? null : Number(totalHeader);
  if (response.status === 204) return { data: null, total };

  const data = await response.json().catch(() => null);
  if (!response.ok) {
    if (response.status === 401 && token) onUnauthorized();
    const fields = data?.fields;
    const detail = fields ? Object.values(fields).join(' ') : '';
    const message = detail && !detail.includes(data?.message)
      ? detail
      : (data?.message || STATUS_MESSAGES[response.status] || 'Ocurrió un error inesperado.');
    throw new ApiError(message, response.status, fields);
  }
  return { data, total };
}

const request = async (method, path, body) => (await send(method, path, body)).data;

export const api = {
  // Authentication
  login: (email, password) => request('POST', '/api/auth/login', { email, password }),
  register: data => request('POST', '/api/auth/register', data),
  me: () => request('GET', '/api/auth/me'),

  // Public figures
  stats: () => request('GET', '/api/stats'),

  // Users, notifications and suggestions
  users: () => request('GET', '/api/users'),
  updateUser: (id, data) => request('PUT', `/api/users/${id}`, data),
  toggleBlocked: id => request('PATCH', `/api/users/${id}/block`),
  notifications: userId => request('GET', `/api/users/${userId}/notifications`),
  markNotificationRead: id => request('PATCH', `/api/notifications/${id}/read`),
  markAllNotificationsRead: userId => request('PATCH', `/api/users/${userId}/notifications/read`),
  suggestions: userId => request('GET', `/api/users/${userId}/suggestions`),

  // Products (the seller is taken from the session on the server)
  products: () => request('GET', '/api/products'),
  createProduct: data => request('POST', '/api/products', data),
  deleteProduct: id => request('DELETE', `/api/products/${id}`),
  uploadProductImage: (id, file) => {
    const form = new FormData();
    form.append('image', file);
    return request('POST', `/api/products/${id}/image`, form);
  },

  // Auctions and bids (the bidder is taken from the session on the server)
  auctions: () => request('GET', '/api/auctions?status=all'),
  createAuction: data => request('POST', '/api/auctions', data),
  closeAuction: id => request('POST', `/api/auctions/${id}/close`),
  bids: () => request('GET', '/api/bids'),
  placeBid: (auctionId, amount) => request('POST', `/api/auctions/${auctionId}/bids`, { amount }),

  // Administrator: audit log (paged) and auction report
  auditLog: async (table = '', page = 0, size = 50) => {
    const query = `page=${page}&limit=${size}${table ? `&table=${encodeURIComponent(table)}` : ''}`;
    const { data, total } = await send('GET', `/api/audit?${query}`);
    return { items: data || [], total: total ?? (data || []).length };
  },
  auctionSummary: () => request('GET', '/api/admin/auction-summary')
};

/** Full address of an image served by the API (e.g. /api/products/3/image) */
export const imageAddress = url => (url && url.startsWith('/api/') ? API_URL + url : url);
