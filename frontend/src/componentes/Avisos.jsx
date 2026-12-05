import { useAvisos } from '../contexto/AvisosContext';

/** Muestra los mensajes temporales en la esquina inferior (RNF02) */
export default function Avisos() {
  const { avisos } = useAvisos();
  return (
    <div className="avisos" aria-live="polite">
      {avisos.map(a => <div key={a.id} className={`aviso aviso--${a.tipo}`}>{a.mensaje}</div>)}
    </div>
  );
}
