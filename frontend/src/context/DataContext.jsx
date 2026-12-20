/* =========================================================
   Data context: loads products, auctions, bids, notifications
   and suggestions from the REST API, keeps the session token
   and receives live updates from the server (Server-Sent Events).
   ========================================================= */
import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { api, API_URL, setUnauthorizedHandler } from '../api/client';
import { readSession, saveSession } from '../data/session';
import {
  collectUsers, mapAuction, mapBid, mapNotification, mapProduct, mapSuggestion, mapUser
} from '../data/mappers';

const DataContext = createContext(null);
const EMPTY_DATA = {
  users: [], products: [], auctions: [], bids: [], notifications: [], suggestions: [],
  stats: { activeAuctions: 0, users: 0, bids: 0 }
};
/** Backup refresh in case the live connection is not available */
const REFRESH_INTERVAL = 60000;
/** Groups several live events that arrive together into one refresh */
const LIVE_DEBOUNCE = 400;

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
  const [session, setSession] = useState(() => readSession());
  const [live, setLive] = useState(false);
  const sessionRef = useRef(session);

  /** Saves the session in the browser and in the state */
  const storeSession = useCallback(next => {
    sessionRef.current = next;
    saveSession(next);
    setSession(next);
  }, []);

  /** Fetches the data; personal data only with a session, the user list only for administrators */
  const refresh = useCallback(async () => {
    let current = sessionRef.current;
    if (current) {
      try {
        // Confirms the session with the server and brings the latest name, role and state
        const me = mapUser(await api.me());
        if (sessionRef.current) {
          current = { ...sessionRef.current, user: me };
          storeSession(current);
        }
      } catch (e) {
        if (e.status === 401) current = null;
      }
    }
    const user = current?.user || null;
    const [products, auctions, bids, stats, notifications, suggestions, users] = await Promise.all([
      api.products(), api.auctions(), api.bids(), api.stats().catch(() => EMPTY_DATA.stats),
      user ? api.notifications(user.id).catch(() => []) : [],
      user && user.role === 'client' ? api.suggestions(user.id).catch(() => []) : [],
      user && user.role === 'admin' ? api.users().catch(() => []) : []
    ]);
    const mappedProducts = products.map(mapProduct);
    const mappedAuctions = auctions.map(mapAuction);
    const mappedBids = bids.map(mapBid);
    setData({
      users: collectUsers(users.map(mapUser), mappedProducts, mappedAuctions, mappedBids, user),
      products: mappedProducts,
      auctions: mappedAuctions,
      bids: mappedBids,
      notifications: notifications.map(mapNotification),
      suggestions: suggestions.map(mapSuggestion),
      stats
    });
  }, [storeSession]);

  // When the server rejects the token (expired or invalid), the session is closed
  useEffect(() => {
    setUnauthorizedHandler(() => { if (sessionRef.current) storeSession(null); });
    return () => setUnauthorizedHandler(null);
  }, [storeSession]);

  const initialLoad = useCallback(() => {
    setStatus('loading');
    refresh()
      .then(() => setStatus('ready'))
      .catch(e => { setLoadError(e.message); setStatus('error'); });
  }, [refresh]);

  useEffect(() => { initialLoad(); }, [initialLoad]);

  // Live updates: the server sends an event on every new auction, bid or closing
  useEffect(() => {
    if (status !== 'ready' || typeof EventSource === 'undefined') return undefined;
    let timer = null;
    const source = new EventSource(`${API_URL}/api/auctions/stream`);
    source.addEventListener('ready', () => setLive(true));
    source.addEventListener('auction', () => {
      clearTimeout(timer);
      timer = setTimeout(() => refresh().catch(() => {}), LIVE_DEBOUNCE);
    });
    source.onerror = () => setLive(false); // the browser reconnects by itself
    return () => { clearTimeout(timer); source.close(); setLive(false); };
  }, [status, refresh]);

  // Backup refresh every minute (also expires sessions and closes finished auctions on screen)
  useEffect(() => {
    const interval = setInterval(() => refresh().catch(() => {}), REFRESH_INTERVAL);
    return () => clearInterval(interval);
  }, [refresh]);

  /**
   * Opens the session ({ token, expiresAt, user }) or closes it (null).
   * The data is loaded before the screen changes, so the counters never show 0 for an instant.
   */
  const openSession = useCallback(async next => {
    sessionRef.current = next;
    saveSession(next);
    await refresh().catch(() => {});
    setSession(sessionRef.current);
  }, [refresh]);

  /** Runs an action against the API and then refreshes the data */
  const run = useCallback(async action => {
    const result = await action();
    await refresh();
    return result;
  }, [refresh]);

  const actions = useMemo(() => ({
    createProduct: async (product, imageFile) => {
      const created = await api.createProduct(product);
      if (imageFile) await api.uploadProductImage(created.productId, imageFile);
      await refresh();
      return created;
    },
    deleteProduct: id => run(() => api.deleteProduct(id)),
    createAuction: auction => run(() => api.createAuction(auction)),
    closeAuction: id => run(() => api.closeAuction(id)),
    placeBid: (auctionId, amount) => run(() => api.placeBid(auctionId, amount)),
    updateUser: (id, changes) => run(() => api.updateUser(id, changes)),
    toggleBlocked: id => run(() => api.toggleBlocked(id)),
    markNotificationRead: id => run(() => api.markNotificationRead(id)),
    markAllNotificationsRead: userId => run(() => api.markAllNotificationsRead(userId))
  }), [run, refresh]);

  if (status !== 'ready') {
    return <ConnectionScreen error={status === 'error' ? loadError : ''} onRetry={initialLoad} />;
  }

  return (
    <DataContext.Provider value={{ data, refresh, actions, session, openSession, live }}>
      {children}
    </DataContext.Provider>
  );
}

export const useData = () => useContext(DataContext);
