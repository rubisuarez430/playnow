import { useTemporizador } from '../hooks/useTemporizador';

/** Cuenta regresiva grande con días, horas, minutos y segundos */
export default function CuentaRegresiva({ fin }) {
  const t = useTemporizador(fin);
  const urgente = t.total > 0 && t.total < 2 * 60 * 60 * 1000;
  const partes = [['dias', 'Días'], ['horas', 'Horas'], ['minutos', 'Min'], ['segundos', 'Seg']];
  return (
    <div className={`cuenta-regresiva ${urgente ? 'urgente' : ''}`}>
      {partes.map(([clave, etiqueta]) => (
        <div key={clave}><strong>{String(t[clave]).padStart(2, '0')}</strong><span>{etiqueta}</span></div>
      ))}
    </div>
  );
}
