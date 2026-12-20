import { formatCurrency, formatDate } from '../utils/format';

/** Bid history of an auction, from highest to lowest */
export default function BidTable({ bids }) {
  if (bids.length === 0) return <p className="text-muted">Aún no hay pujas. ¡Sé el primero!</p>;
  return (
    <div className="table-wrapper mt-1">
      <table>
        <thead><tr><th>Usuario</th><th>Monto</th><th>Fecha</th></tr></thead>
        <tbody>
          {bids.map((b, i) => (
            <tr key={b.id}>
              <td>{i === 0 ? '🏆 ' : ''}{b.user?.firstName}</td>
              <td><strong>{formatCurrency(b.amount)}</strong></td>
              <td>{formatDate(b.date)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
