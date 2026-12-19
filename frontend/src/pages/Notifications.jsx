import { useAuth } from '../context/AuthContext';
import { useData } from '../context/DataContext';
import { formatDate } from '../utils/format';

/** Icon, background and Spanish label of each notification type */
const TYPE_STYLES = {
  outbid: ['⚠️', 'var(--red-soft)', 'Puja superada'],
  new_bid: ['💰', 'var(--green-soft)', 'Nueva puja'],
  auction_won: ['🏆', 'var(--gold-soft)', 'Subasta ganada'],
  auction_finished: ['🔔', 'var(--ink-soft)', 'Subasta finalizada']
};

/** System notifications for the user (RF08) */
export default function Notifications() {
  const { user } = useAuth();
  const { data, actions } = useData();
  const list = data.notifications.filter(n => n.userId === user.id).sort((a, b) => b.date - a.date);

  const markRead = (onlyId = null) =>
    (onlyId === null ? actions.markAllNotificationsRead(user.id) : actions.markNotificationRead(onlyId)).catch(() => {});

  return (
    <>
      <div className="page-header section__title">
        <div><h1>Notificaciones</h1><p>Avisos sobre tus pujas y subastas.</p></div>
        {list.some(n => !n.read) && <button className="btn btn--outline btn--small" onClick={() => markRead()}>Marcar todas como leídas</button>}
      </div>
      {list.length === 0 && <div className="card empty"><p>No tienes notificaciones.</p></div>}
      {list.map(n => {
        const [icon, background, label] = TYPE_STYLES[n.type] || ['🔔', 'var(--ink-soft)', 'Aviso'];
        return (
          <div key={n.id} className={`notification ${n.read ? '' : 'notification--unread'}`}>
            <div className="notification__icon" style={{ background }}>{icon}</div>
            <div className="notification__text"><strong>{label}</strong><p>{n.message}</p><small>{formatDate(n.date)}</small></div>
            {!n.read && <button className="btn btn--outline btn--small" onClick={() => markRead(n.id)}>Marcar leída</button>}
          </div>
        );
      })}
    </>
  );
}
