import { esUrgente } from '../utilidades/formato';

/** Etiqueta de color con el estado de una subasta */
export default function Insignia({ subasta }) {
  if (subasta.estado === 'finalizada') return <span className="insignia insignia--finalizada">Finalizada</span>;
  if (esUrgente(subasta.fin)) return <span className="insignia insignia--urgente">¡Últimos minutos!</span>;
  return <span className="insignia insignia--activa">Activa</span>;
}
