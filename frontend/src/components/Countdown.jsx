import { useCountdown } from '../hooks/useCountdown';
import { HOUR } from '../utils/format';

/** Large countdown with days, hours, minutes and seconds */
export default function Countdown({ end }) {
  const t = useCountdown(end);
  const urgent = t.total > 0 && t.total < 2 * HOUR;
  const parts = [['days', 'Días'], ['hours', 'Horas'], ['minutes', 'Min'], ['seconds', 'Seg']];
  return (
    <div className={`countdown ${urgent ? 'urgent' : ''}`}>
      {parts.map(([key, label]) => (
        <div key={key}><strong>{String(t[key]).padStart(2, '0')}</strong><span>{label}</span></div>
      ))}
    </div>
  );
}
