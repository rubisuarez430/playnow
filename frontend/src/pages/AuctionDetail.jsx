import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useData } from '../context/DataContext';
import { useToast } from '../context/ToastContext';
import { CATEGORY_NAMES } from '../data/categories';
import { formatCurrency, formatDate, fullName } from '../utils/format';
import BidForm from '../components/BidForm';
import BidTable from '../components/BidTable';
import ConfirmModal from '../components/ConfirmModal';
import Countdown from '../components/Countdown';
import ProductImage from '../components/ProductImage';
import StatusBadge from '../components/StatusBadge';
import NotFound from './NotFound';

/** Auction detail: product, countdown and bids (RF06, RF07) */
export default function AuctionDetail() {
  const { id } = useParams();
  const { data, actions, live } = useData();
  const { user } = useAuth();
  const { showToast } = useToast();
  const [confirmClose, setConfirmClose] = useState(false);

  const auction = data.auctions.find(a => a.id === Number(id));
  const product = auction && data.products.find(p => p.id === auction.productId);
  if (!auction || !product) return <NotFound />;
  const seller = product.seller;
  const bids = data.bids.filter(b => b.auctionId === auction.id).sort((a, b) => b.amount - a.amount);

  /** Sends the bid to the API; the API checks the amount and notifies the seller and the outbid user (RF07, RF08) */
  const placeBid = async amount => {
    try {
      await actions.placeBid(auction.id, amount);
      showToast(`¡Puja de ${formatCurrency(amount)} registrada!`, 'success');
    } catch (e) {
      showToast(e.message, 'error');
    }
  };

  /** The administrator closes the auction early (RF12) */
  const closeAuction = async () => {
    setConfirmClose(false);
    try {
      await actions.closeAuction(auction.id);
      showToast('Subasta cerrada y ganador declarado.', 'success');
    } catch (e) {
      showToast(e.message, 'error');
    }
  };

  let panel;
  if (auction.status === 'finished') {
    const winner = auction.winner;
    panel = <p className="mt-1"><strong>Subasta finalizada.</strong> {winner ? `Ganador: ${fullName(winner)}` : 'Sin ofertas.'}</p>;
  } else if (!user) {
    panel = (<><p className="mt-1 text-muted">Inicia sesión para participar en esta subasta.</p>
      <Link to="/login" className="btn btn--gold btn--block mt-1">Iniciar sesión para pujar</Link></>);
  } else if (user.role === 'admin') {
    panel = <button className="btn btn--danger btn--block mt-1" onClick={() => setConfirmClose(true)}>Cerrar subasta y declarar ganador</button>;
  } else if (user.id === product.sellerId) {
    panel = <p className="mt-1 text-muted">Esta es tu subasta. No puedes pujar en tus propios productos.</p>;
  } else {
    panel = <BidForm key={auction.currentPrice} auction={auction} onBid={placeBid} />;
  }

  return (
    <>
      <div className="breadcrumbs"><Link to="/auctions">Subastas</Link> / {product.name}</div>
      <div className="detail">
        <div>
          <div style={{ position: 'relative' }}>
            <ProductImage category={product.category} imageUrl={product.imageUrl} alt={product.name} className="detail__image" />
            <span className="badge-floating"><StatusBadge auction={auction} /></span>
          </div>
          <div className="card mt-1">
            <h2>{product.name}</h2>
            <p className="mt-1">{product.description}</p>
            <dl className="details-list">
              <dt>Categoría</dt><dd>{CATEGORY_NAMES[product.category]}</dd>
              <dt>Vendedor</dt><dd>{fullName(seller)}</dd>
              <dt>Precio inicial</dt><dd>{formatCurrency(product.startingPrice)}</dd>
              <dt>Incremento mínimo</dt><dd>{formatCurrency(auction.minIncrement)}</dd>
              <dt>Cierra</dt><dd>{formatDate(auction.end)}</dd>
            </dl>
          </div>
        </div>
        <aside className="card bid-panel">
          <span className="text-muted">{auction.status === 'active' ? 'Puja actual' : 'Precio final'}</span>
          <div className="price-large">{formatCurrency(auction.currentPrice)}</div>
          <Countdown end={auction.end} />
          {auction.status === 'active' && (
            <span className={`live-dot ${live ? 'live-dot--on' : ''}`}>{live ? 'Pujas en vivo' : 'Actualización cada minuto'}</span>
          )}
          {panel}
          <h3 className="mt-2">Historial de pujas ({bids.length})</h3>
          <BidTable bids={bids} />
        </aside>
      </div>
      <ConfirmModal
        open={confirmClose}
        title="Cerrar subasta"
        message="¿Cerrar esta subasta ahora? Esta acción no se puede deshacer."
        confirmText="Cerrar subasta"
        onConfirm={closeAuction}
        onCancel={() => setConfirmClose(false)}
      />
    </>
  );
}
