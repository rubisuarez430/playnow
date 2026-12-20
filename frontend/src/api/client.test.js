import { afterEach, describe, expect, it, vi } from 'vitest';
import { api, ApiError, setUnauthorizedHandler } from './client';
import { saveSession } from '../data/session';

function mockFetch(status, body, headers = {}) {
  const fetchMock = vi.fn().mockResolvedValue({
    ok: status >= 200 && status < 300,
    status,
    headers: { get: name => headers[name] ?? null },
    json: () => Promise.resolve(body)
  });
  vi.stubGlobal('fetch', fetchMock);
  return fetchMock;
}

afterEach(() => {
  vi.unstubAllGlobals();
  setUnauthorizedHandler(null);
});

describe('API client', () => {
  it('sends the session token in the Authorization header', async () => {
    saveSession({ token: 'abc.def.ghi', expiresAt: new Date(Date.now() + 60000).toISOString(), user: { id: 2 } });
    const fetchMock = mockFetch(200, []);
    await api.products();
    expect(fetchMock.mock.calls[0][1].headers.Authorization).toBe('Bearer abc.def.ghi');
  });

  it('does not send a token without a session', async () => {
    const fetchMock = mockFetch(200, []);
    await api.products();
    expect(fetchMock.mock.calls[0][1].headers.Authorization).toBeUndefined();
  });

  it('only sends the amount when bidding (the bidder comes from the token)', async () => {
    const fetchMock = mockFetch(201, { bidId: 1 });
    await api.placeBid(6, 470000);
    expect(JSON.parse(fetchMock.mock.calls[0][1].body)).toEqual({ amount: 470000 });
  });

  it('closes the session when the server rejects the token (401)', async () => {
    saveSession({ token: 'expired', expiresAt: new Date(Date.now() + 60000).toISOString(), user: { id: 2 } });
    mockFetch(401, { message: 'La sesión expiró. Inicia sesión de nuevo.' });
    const handler = vi.fn();
    setUnauthorizedHandler(handler);
    await expect(api.me()).rejects.toThrow('La sesión expiró');
    expect(handler).toHaveBeenCalled();
  });

  it('shows the validation messages of the fields', async () => {
    mockFetch(400, { message: 'Datos inválidos', fields: { amount: 'El monto es obligatorio.' } });
    await expect(api.placeBid(1, null)).rejects.toMatchObject({ status: 400, message: 'El monto es obligatorio.' });
  });

  it('uses a clear message for too many attempts (429)', async () => {
    mockFetch(429, null);
    const error = await api.login('a@b.co', 'x').catch(e => e);
    expect(error).toBeInstanceOf(ApiError);
    expect(error.message).toMatch(/demasiados intentos/i);
  });

  it('reads the total of the audit log from X-Total-Count', async () => {
    mockFetch(200, [{ auditId: 1 }], { 'X-Total-Count': '240' });
    expect(await api.auditLog('', 0, 50)).toEqual({ items: [{ auditId: 1 }], total: 240 });
  });

  it('reports a clear message when the server cannot be reached', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));
    await expect(api.products()).rejects.toMatchObject({ status: 0 });
  });
});
