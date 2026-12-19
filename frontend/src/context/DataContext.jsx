/* =========================================================
   Data context: loads users, products, auctions, bids,
   notifications and suggestions from the REST API and
   shares them with every component.
   ========================================================= */
import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { api, API_URL } from '../api/client';
import { readSession, saveSession } from '../data/session';
import { mapAuction, mapBid, mapNotification, mapProduct, mapSuggestion, mapUser } from '../data/mappers';

const DataContext = createContext(null);
const EMPTY_DATA = { users: [], products: [], auctions: [], bids: [], notifications: [], suggestions: [] };
const REFRESH_INTERVAL = 15000;

/** Screen shown while connecting to the API, or when the connection fails */
function ConnectionScreen({ error, onRetry }) {
  return (
    <div style={{ minHeight: '100vh', display: 'grid', placeItems: 'center', padding: '2rem' }}>
      <div className="card" style={{ maxWidth: 460, textAlign: 'center' }}>
        <h2>{error ? 'No pudimos conectar con PlayNow' : 'Conectando con PlayNow…'}</h2>
        <p className="mt-1 text-muted">
          {error || 'Estamos cargando las subastas. La primera vez puede tardar hasta un minuto mientras el servidor se activa.'}
        </p>
        {error && <button className="btn btn--primary mt-1" onClick={onRetry}>Reintentar</button>}
        <p className="mt-1 text-muted" style={{ fontSize: '.8rem' }}>Servidor: {API_URL || window.location.origin}</p>
      </div>
    </div>
  );
}

export function DataProvider({ children }) {
  const [data, setData] = useState(EMPTY_DATA);
  const [status, setStatus] = useState('loading'); // loading | ready | error
  const [loadError, setLoadError] = useState('');
  const [sessionUserId, setSessionUserId] = useState(() => readSession()?.userId ?? null);
  const sessionRef = useRef(sessionUserId);

  /** Fetches every collection from the API */
  const refresh = useCallback(async () => {
    const userId = sessionRef.current;
    const [users, products, auctions, bids, notifications, suggestions] = await Promise.all([
      api.users(), api.products(), api.auctions(), api.bids(),
      userId ? api.notifications(userId).catch(() => []) : [],
      userId ? api.suggestions(userId).catch(() => []) : []
    ]);
    setData({
      users: users.map(mapUser),
      products: products.map(mapProduct),
      auctions: auctions.map(mapAuction),
      bids: bids.map(mapBid),
      notifications: notifications.map(mapNotification),
      suggestions: suggestions.map(mapSuggestion)
    });
  }, []);

  const initialLoad = useCallback(() => {
    setStatus('loading');
    refresh()
      .then(() => setStatus('ready'))
      .catch(e => { setLoadError(e.message); setStatus('error'); });
  }, [refresh]);

  useEffect(() => { initialLoad(); }, [initialLoad]);

  // Refreshes every 15 seconds to show other users' bids
  useEffect(() => {
    const interval = setInterval(() => refresh().catch(() => {}), REFRESH_INTERVAL);
    return () => clearInterval(interval);
  }, [refresh]);

  /** Opens (or closes, with null) the session and reloads the user's data */
  const openSession = useCallback(async userId => {
    sessionRef.current = userId;
    saveSession(userId);
    setSessionUserId(userId);
    await refresh();
  }, [refresh]);

  /** Runs an action against the API and then refreshes the data */
  const run = useCallback(async action => {
    const result = await action();
    await refresh();
    return result;
  }, [refresh]);

  const actions = useMemo(() => ({
    createProduct: product => run(() => api.createProduct(product)),
    deleteProduct: id => run(() => api.deleteProduct(id)),
    createAuction: auction => run(() => api.createAuction(auction)),
    closeAuction: id => run(() => api.closeAuction(id)),
    placeBid: (auctionId, userId, amount) => run(() => api.placeBid(auctionId, userId, amount)),
    updateUser: (id, changes) => run(() => api.updateUser(id, changes)),
    toggleBlocked: id => run(() => api.toggleBlocked(id)),
    markNotificationRead: id => run(() => api.markNotificationRead(id)),
    markAllNotificationsRead: userId => run(() => api.markAllNotificationsRead(userId))
  }), [run]);

  if (status !== 'ready') {
    return <ConnectionScreen error={status === 'error' ? loadError : ''} onRetry={initialLoad} />;
  }

  return (
    <DataContext.Provider value={{ data, refresh, actions, sessionUserId, openSession }}>
      {children}
    </DataContext.Provider>
  );
}

export const useData = () => useContext(DataContext);
