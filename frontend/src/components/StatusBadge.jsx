import { isEndingSoon } from '../utils/format';

/** Colored label with the status of an auction */
export default function StatusBadge({ auction }) {
  if (auction.status === 'finished') return <span className="badge badge--finished">Finalizada</span>;
  if (isEndingSoon(auction.end)) return <span className="badge badge--urgent">¡Últimos minutos!</span>;
  return <span className="badge badge--active">Activa</span>;
}
