import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useData } from '../context/DataContext';
import { useToast } from '../context/ToastContext';
import { toApiDate } from '../data/mappers';
import { formatCurrency } from '../utils/format';

/** Local date and time (plus the given minutes) in the format used by datetime-local inputs */
const localDateTime = (minutes = 0) =>
  new Date(Date.now() + minutes * 60000 - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 16);

/** Form to create an auction from one of the user's products (RF05) */
export default function CreateAuction() {
  const { user } = useAuth();
  const { data, actions } = useData();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [auction, setAuction] = useState({ productId: '', start: localDateTime(2), end: localDateTime(2 + 7 * 24 * 60), minIncrement: '10000' });
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  // Only the user's products without an active auction are listed
  const busy = data.auctions.filter(a => a.status === 'active').map(a => a.productId);
  const available = data.products.filter(p => p.sellerId === user.id && !busy.includes(p.id));

  const handleChange = e => setAuction({ ...auction, [e.target.name]: e.target.value });

  const handleSubmit = async event => {
    event.preventDefault();
    const start = new Date(auction.start).getTime();
    const end = new Date(auction.end).getTime();
    const minIncrement = Number(auction.minIncrement);
    if (!auction.productId) return setError('Selecciona un producto.');
    if (!start || !end || end <= start) return setError('La fecha de finalización debe ser posterior a la de inicio.');
    if (end <= Date.now()) return setError('La fecha de finalización debe estar en el futuro.');
    if (!minIncrement || minIncrement < 1000) return setError('El incremento mínimo debe ser de al menos $1.000.');
    setError('');
    setSending(true);
    try {
      const created = await actions.createAuction({
        productId: Number(auction.productId), startDate: toApiDate(auction.start),
        endDate: toApiDate(auction.end), minIncrement
      });
      showToast('Subasta creada con éxito.', 'success');
      navigate(`/auctions/${created.auctionId}`);
    } catch (e) {
      setError(e.message);
      setSending(false);
    }
  };

  return (
    <>
      <div className="page-header"><h1>Crear subasta</h1><p>Elige uno de tus productos y define las reglas de la subasta.</p></div>
      <div className="card" style={{ maxWidth: 720 }}>
        {available.length === 0 ? (
          <div className="empty"><p>No tienes productos disponibles para subastar.</p><Link to="/publish" className="btn btn--gold mt-1">Publicar un producto</Link></div>
        ) : (
          <form className="form" onSubmit={handleSubmit} noValidate>
            <div className="field">
              <label htmlFor="productId">Producto</label>
              <select id="productId" name="productId" value={auction.productId} onChange={handleChange}>
                <option value="">Selecciona un producto</option>
                {available.map(p => <option key={p.id} value={p.id}>{p.name} — {formatCurrency(p.startingPrice)}</option>)}
              </select>
              <small>Solo aparecen tus productos que no tienen una subasta activa.</small>
            </div>
            <div className="field-row">
              <div className="field"><label htmlFor="start">Fecha de inicio</label><input id="start" name="start" type="datetime-local" value={auction.start} onChange={handleChange} /></div>
              <div className="field"><label htmlFor="end">Fecha de finalización</label><input id="end" name="end" type="datetime-local" value={auction.end} onChange={handleChange} /></div>
            </div>
            <div className="field"><label htmlFor="minIncrement">Incremento mínimo por puja (COP)</label><input id="minIncrement" name="minIncrement" type="number" min="1000" step="1000" value={auction.minIncrement} onChange={handleChange} /></div>
            {error && <span className="error-message">{error}</span>}
            <small className="text-muted">La subasta debe durar entre 1 hora y 30 días.</small>
            <button className="btn btn--primary" type="submit" disabled={sending}>{sending ? 'Creando…' : 'Crear subasta'}</button>
          </form>
        )}
      </div>
    </>
  );
}
