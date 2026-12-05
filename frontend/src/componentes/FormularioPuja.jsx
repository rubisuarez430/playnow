import { useState } from 'react';
import { moneda } from '../utilidades/formato';

/**
 * Formulario para pujar. Valida que el monto supere el precio
 * actual más el incremento mínimo (RF07).
 */
export default function FormularioPuja({ subasta, onPujar }) {
  const minimo = subasta.precioActual + subasta.incrementoMinimo;
  const [monto, setMonto] = useState(String(minimo));
  const [error, setError] = useState('');

  const manejarEnvio = evento => {
    evento.preventDefault();
    const valor = Number(monto);
    if (!valor || valor < minimo) {
      setError(`La puja debe ser de al menos ${moneda(minimo)}.`);
      return;
    }
    setError('');
    onPujar(valor);
  };

  return (
    <form className="formulario mt-1" onSubmit={manejarEnvio} noValidate>
      <div className="campo">
        <label htmlFor="montoPuja">Tu oferta (mínimo {moneda(minimo)})</label>
        <input id="montoPuja" type="number" min={minimo} step="1000" value={monto} onChange={e => setMonto(e.target.value)} />
        {error && <span className="mensaje-error">{error}</span>}
      </div>
      <button className="btn btn--dorado btn--bloque" type="submit">Pujar ahora</button>
    </form>
  );
}
