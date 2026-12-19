import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useData } from '../context/DataContext';
import { formatCurrency, formatDate } from '../utils/format';
import DataTable from '../components/DataTable';
import StatusBadge from '../components/StatusBadge';

/** History of auctions created, won and lost (RF09) */
export default function History() {
  const { user } = useAuth();
  const { data } = useData();
  const [tab, setTab] = useState('created');

  const myProductIds = data.products.filter(p => p.sellerId === user.id).map(p => p.id);
  const joined = [...new Set(data.bids.filter(b => b.userId === user.id).map(b => b.auctionId))]
    .map(id => data.auctions.find(a => a.id === id)).filter(Boolean);
  const lists = {
    created: data.auctions.filter(a => myProductIds.includes(a.productId)),
    won: joined.filter(a => a.status === 'finished' && a.winnerId === user.id),
    lost: joined.filter(a => a.status === 'finished' && a.winnerId !== user.id)
  };

  const rows = lists[tab].map(a => {
    const product = data.products.find(p => p.id === a.productId);
    const myBest = data.bids.filter(b => b.auctionId === a.id && b.userId === user.id).reduce((max, b) => Math.max(max, b.amount), 0);
    return {
      key: a.id,
      cells: [<Link to={`/auctions/${a.id}`}>{product?.name}</Link>, <StatusBadge auction={a} />, formatCurrency(a.currentPrice), myBest ? formatCurrency(myBest) : '—', formatDate(a.end)]
    };
  });

  return (
    <>
      <div className="page-header"><h1>Historial</h1><p>Consulta las subastas que creaste, ganaste o perdiste.</p></div>
      <div className="card">
        <div className="tabs" role="tablist">
          {[['created', 'Creadas'], ['won', 'Ganadas'], ['lost', 'Perdidas']].map(([key, label]) => (
            <button key={key} role="tab" className={`tab ${tab === key ? 'active' : ''}`} onClick={() => setTab(key)}>
              {label} ({lists[key].length})
            </button>
          ))}
        </div>
        <DataTable columns={['Producto', 'Estado', 'Precio actual/final', 'Mi mejor puja', 'Cierre']} rows={rows} emptyText="No hay subastas en esta sección." />
      </div>
    </>
  );
}
