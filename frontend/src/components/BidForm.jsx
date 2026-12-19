import { useState } from 'react';
import { formatCurrency } from '../utils/format';

/**
 * Bid form. Checks that the amount is at least the current
 * price plus the minimum increment (RF07).
 */
export default function BidForm({ auction, onBid }) {
  const minimum = auction.currentPrice + auction.minIncrement;
  const [amount, setAmount] = useState(String(minimum));
  const [error, setError] = useState('');

  const handleSubmit = event => {
    event.preventDefault();
    const value = Number(amount);
    if (!value || value < minimum) {
      setError(`La puja debe ser de al menos ${formatCurrency(minimum)}.`);
      return;
    }
    setError('');
    onBid(value);
  };

  return (
    <form className="form mt-1" onSubmit={handleSubmit} noValidate>
      <div className="field">
        <label htmlFor="bidAmount">Tu oferta (mínimo {formatCurrency(minimum)})</label>
        <input id="bidAmount" type="number" min={minimum} step="1000" value={amount} onChange={e => setAmount(e.target.value)} />
        {error && <span className="error-message">{error}</span>}
      </div>
      <button className="btn btn--gold btn--block" type="submit">Pujar ahora</button>
    </form>
  );
}
