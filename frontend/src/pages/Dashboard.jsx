import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useData } from '../context/DataContext';
import AuctionCard from '../components/AuctionCard';
import ProductImage from '../components/ProductImage';

/** Small card with one summary figure */
function StatCard({ icon, background, value, label }) {
  return (
    <div className="card stat">
      <div className="stat__icon" style={{ background }}>{icon}</div>
      <div><strong>{value}</strong><span>{label}</span></div>
    </div>
  );
}

/** Summary of the client's activity */
export default function Dashboard() {
  const { user } = useAuth();
  const { data } = useData();

  const myProductIds = data.products.filter(p => p.sellerId === user.id).map(p => p.id);
  const myAuctions = data.auctions.filter(a => myProductIds.includes(a.productId));
  const myBids = data.bids.filter(b => b.userId === user.id);
  const won = data.auctions.filter(a => a.winnerId === user.id);
  const unread = data.notifications.filter(n => n.userId === user.id && !n.read).length;
  const participating = [...new Set(myBids.map(b => b.auctionId))]
    .map(id => data.auctions.find(a => a.id === id))
    .filter(a => a && a.status === 'active');
  const suggestions = data.suggestions.filter(s => s.userId === user.id);

  return (
    <>
      <div className="card welcome">
        <div><h1>Hola, {user.firstName} 👋</h1><p className="text-muted">Este es el resumen de tu actividad en PlayNow.</p></div>
        <Link to="/publish" className="btn btn--primary">+ Publicar producto</Link>
      </div>
      <div className="grid grid--4">
        <StatCard icon="🔨" background="var(--gold-soft)" value={myAuctions.length} label="Subastas creadas" />
        <StatCard icon="💰" background="var(--green-soft)" value={myBids.length} label="Pujas realizadas" />
        <StatCard icon="🏆" background="var(--ink-soft)" value={won.length} label="Subastas ganadas" />
        <StatCard icon="🔔" background="var(--red-soft)" value={unread} label="Notificaciones sin leer" />
      </div>

      <section className="section mt-2">
        <div className="section__title"><h2>Subastas en las que participas</h2><Link to="/history">Ver historial →</Link></div>
        {participating.length > 0
          ? <div className="grid grid--3">{participating.map(a => <AuctionCard key={a.id} auction={a} />)}</div>
          : <div className="card empty"><p>Todavía no participas en ninguna subasta activa.</p><Link className="btn btn--gold mt-1" to="/auctions">Explorar subastas</Link></div>}
      </section>

      {suggestions.length > 0 && (
        <section className="section">
          <h2 style={{ marginBottom: '1rem' }}>Recomendado para ti ✨</h2>
          <div className="grid grid--2">
            {suggestions.map(s => {
              const product = data.products.find(p => p.id === s.productId);
              const auction = data.auctions.find(a => a.productId === s.productId && a.status === 'active');
              if (!product || !auction) return null;
              return (
                <div key={s.productId} className="card" style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
                  <div style={{ width: 72, height: 72, flexShrink: 0, borderRadius: 12, overflow: 'hidden' }}>
                    <ProductImage category={product.category} imageUrl={product.imageUrl} alt={product.name} style={{ height: 72 }} />
                  </div>
                  <div style={{ flex: 1 }}><h3>{product.name}</h3><small className="text-muted">{s.reason}</small></div>
                  <Link to={`/auctions/${auction.id}`} className="btn btn--outline btn--small">Ver</Link>
                </div>
              );
            })}
          </div>
        </section>
      )}
    </>
  );
}
