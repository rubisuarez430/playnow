import { describe, expect, it } from 'vitest';
import { collectUsers, mapBid, mapProduct, mapUserRef, toApiDate, toMillis } from './mappers';
import { formatDate } from '../utils/format';

// The tests run with the browser in Tokyo (UTC+9) to prove that dates do not depend on the user's time zone
describe('Colombia time zone', () => {
  it('reads API dates as Colombia time in any browser', () => {
    expect(toMillis('2026-12-18T20:00:00.123456')).toBe(Date.UTC(2026, 11, 19, 1, 0, 0));
  });

  it('sends the chosen date to the API as Colombia time', () => {
    const tokyoNine = '2026-12-19T09:00';
    expect(toApiDate(tokyoNine)).toBe('2026-12-18T19:00:00');
  });

  it('shows dates in Colombia time', () => {
    expect(formatDate(Date.UTC(2026, 11, 19, 1, 0, 0))).toMatch(/08:00|8:00/);
  });

  it('returns null for an empty date', () => {
    expect(toMillis(null)).toBeNull();
  });
});

describe('public user references', () => {
  it('splits the full name and keeps only the id and the name', () => {
    expect(mapUserRef({ userId: 4, fullName: 'Diego Fernando Pérez' }))
      .toEqual({ id: 4, firstName: 'Diego', lastName: 'Fernando Pérez', public: true });
  });

  it('builds the list of known users without repeating them', () => {
    const product = mapProduct({ productId: 1, name: 'Reloj', startingPrice: '1000', seller: { userId: 2, fullName: 'Andrés Rojas' } });
    const bid = mapBid({ bidId: 1, auctionId: 1, amount: '2000', user: { userId: 2, fullName: 'Andrés Rojas' }, createdAt: null });
    const me = { id: 3, firstName: 'Camila', lastName: 'Vargas', email: 'c@correo.com', role: 'client' };
    const users = collectUsers([], [product], [], [bid], me);
    expect(users.map(u => u.id).sort()).toEqual([2, 3]);
    expect(users.find(u => u.id === 3).email).toBe('c@correo.com');
  });
});
