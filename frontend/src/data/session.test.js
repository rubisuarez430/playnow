import { describe, expect, it } from 'vitest';
import { currentToken, readSession, saveSession } from './session';

describe('browser session', () => {
  it('saves and reads the session', () => {
    saveSession({ token: 't1', expiresAt: new Date(Date.now() + 60000).toISOString(), user: { id: 2 } });
    expect(readSession().user.id).toBe(2);
    expect(currentToken()).toBe('t1');
  });

  it('discards an expired session', () => {
    saveSession({ token: 't1', expiresAt: new Date(Date.now() - 1000).toISOString(), user: { id: 2 } });
    expect(readSession()).toBeNull();
    expect(localStorage.getItem('playnow_session')).toBeNull();
  });

  it('ignores sessions of the old version (without token)', () => {
    localStorage.setItem('playnow_session', JSON.stringify({ userId: 2 }));
    expect(readSession()).toBeNull();
  });
});
