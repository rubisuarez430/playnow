import { useCountdown } from '../hooks/useCountdown';
import { formatTimeLeft, HOUR } from '../utils/format';

/** Short text with the time left before an auction ends */
export default function Timer({ end }) {
  const timeLeft = useCountdown(end);
  const urgent = timeLeft.total > 0 && timeLeft.total < 2 * HOUR;
  return <span className={`timer ${urgent ? 'urgent' : ''}`}>⏱ {formatTimeLeft(timeLeft)}</span>;
}
