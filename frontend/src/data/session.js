/* =========================================================
   Session of the logged-in user, stored in the browser:
   the signed token issued by the API, its expiration and
   the basic data of the user. The server checks the token
   on every request, so editing this data gives no access.
   ========================================================= */
const SESSION_KEY = 'playnow_session';

/** Returns the saved session, or null when there is none or it already expired */
export function readSession() {
  try {
    const session = JSON.parse(localStorage.getItem(SESSION_KEY));
    if (!session?.token || !session?.user) return null;
    if (session.expiresAt && new Date(session.expiresAt).getTime() <= Date.now()) {
      localStorage.removeItem(SESSION_KEY);
      return null;
    }
    return session;
  } catch (e) {
    return null;
  }
}

/** Saves the session ({ token, expiresAt, user }) or deletes it with null */
export function saveSession(session) {
  try {
    if (session) localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    else localStorage.removeItem(SESSION_KEY);
  } catch (e) { /* storage not available */ }
}

/** Token of the current session, used by the HTTP client */
export const currentToken = () => readSession()?.token || null;
