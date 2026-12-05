import { useTemporizador } from '../hooks/useTemporizador';
import { textoTiempo } from '../utilidades/formato';

/** Texto con el tiempo que falta para que termine una subasta */
export default function Temporizador({ fin }) {
  const tiempo = useTemporizador(fin);
  const urgente = tiempo.total > 0 && tiempo.total < 2 * 60 * 60 * 1000;
  return <span className={`temporizador ${urgente ? 'urgente' : ''}`}>⏱ {textoTiempo(tiempo)}</span>;
}
