/* =========================================================
   Formatting helpers: currency, dates and remaining time
   ========================================================= */
export const HOUR = 60 * 60 * 1000;
export const DAY = 24 * HOUR;

const currencyFormat = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 });

export const formatCurrency = value => currencyFormat.format(value);

/** Date shown in Colombia time, the platform's time zone */
export const formatDate = ms =>
  new Date(ms).toLocaleString('es-CO', { timeZone: 'America/Bogota', day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });

export const fullName = user => (user ? `${user.firstName} ${user.lastName}` : '—');

/** Days, hours, minutes and seconds left until a date */
export function getTimeLeft(end) {
  const ms = Math.max(0, end - Date.now());
  return {
    total: ms,
    days: Math.floor(ms / DAY),
    hours: Math.floor((ms % DAY) / HOUR),
    minutes: Math.floor((ms % HOUR) / 60000),
    seconds: Math.floor((ms % 60000) / 1000)
  };
}

/** Short remaining-time text, e.g. "2d 5h 30m" or "00:45:12" */
export function formatTimeLeft(t) {
  if (t.total === 0) return 'Finalizada';
  if (t.days > 0) return `${t.days}d ${t.hours}h ${t.minutes}m`;
  const pad = n => String(n).padStart(2, '0');
  return `${pad(t.hours)}:${pad(t.minutes)}:${pad(t.seconds)}`;
}

/** True when less than two hours are left */
export const isEndingSoon = end => end - Date.now() > 0 && end - Date.now() < 2 * HOUR;
