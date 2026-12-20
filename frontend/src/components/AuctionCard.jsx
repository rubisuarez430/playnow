import { Link } from 'react-router-dom';
import { useData } from '../context/DataContext';
import { CATEGORY_NAMES } from '../data/categories';
import { formatCurrency } from '../utils/format';
import ProductImage from './ProductImage';
import StatusBadge from './StatusBadge';
import Timer from './Timer';

/** Card with an auction summary (reused in several screens) */
export default function AuctionCard({ auction }) {
  const { data } = useData();
  const product = data.products.find(p => p.id === auction.productId);
  if (!product) return null;

  return (
    <article className="card auction-card">
      <div style={{ position: 'relative' }}>
        <ProductImage category={product.category} imageUrl={product.imageUrl} alt={product.name} />
        <span className="badge-floating"><StatusBadge auction={auction} /></span>
      </div>
      <div className="auction-card__body">
        <span className="text-muted" style={{ fontSize: '.8rem' }}>{CATEGORY_NAMES[product.category]}</span>
        <h3>{product.name}</h3>
        <div className="auction-card__price">
          <small>{auction.status === 'active' ? 'Puja actual' : 'Precio final'}</small>
          {formatCurrency(auction.currentPrice)}
        </div>
        <div className="auction-card__footer">
          <Timer end={auction.end} />
          <Link to={`/auctions/${auction.id}`} className="btn btn--primary btn--small">Ver subasta</Link>
        </div>
      </div>
    </article>
  );
}
