/* =========================================================
   Session of the logged-in user, stored in the browser.
   Platform data comes from the REST API.
   ========================================================= */
const SESSION_KEY = 'playnow_session';

export function readSession() {
  try { return JSON.parse(localStorage.getItem(SESSION_KEY)); } catch (e) { return null; }
}

export function saveSession(userId) {
  try {
    if (userId) localStorage.setItem(SESSION_KEY, JSON.stringify({ userId }));
    else localStorage.removeItem(SESSION_KEY);
  } catch (e) { /* storage not available */ }
}
