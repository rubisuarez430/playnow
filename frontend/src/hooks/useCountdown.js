import { useEffect, useState } from 'react';
import { getTimeLeft } from '../utils/format';

/**
 * Custom hook: returns the time left until "end" and refreshes it every second.
 */
export function useCountdown(end) {
  const [timeLeft, setTimeLeft] = useState(() => getTimeLeft(end));

  useEffect(() => {
    setTimeLeft(getTimeLeft(end));
    const interval = setInterval(() => setTimeLeft(getTimeLeft(end)), 1000);
    return () => clearInterval(interval); // cleared when the component unmounts
  }, [end]);

  return timeLeft;
}
