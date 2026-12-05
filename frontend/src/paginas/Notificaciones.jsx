import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import { fechaCorta } from '../utilidades/formato';

const ESTILOS = {
  'Puja superada': ['⚠️', 'var(--rojo-suave)'],
  'Nueva puja': ['💰', 'var(--verde-suave)'],
  'Subasta ganada': ['🏆', 'var(--dorado-suave)'],
  'Subasta finalizada': ['🔔', 'var(--tinta-suave)']
};

/** Avisos del sistema para el usuario (RF08) */
export default function Notificaciones() {
  const { usuario } = useAuth();
  const { datos, actualizar } = useDatos();
  const lista = datos.notificaciones.filter(n => n.idUsuario === usuario.id).sort((a, b) => b.fecha - a.fecha);

  const marcarLeidas = (soloId = null) => actualizar(d => ({
    ...d,
    notificaciones: d.notificaciones.map(n =>
      n.idUsuario === usuario.id && (soloId === null || n.id === soloId) ? { ...n, leida: true } : n)
  }));

  return (
    <>
      <div className="encabezado-pagina seccion__titulo">
        <div><h1>Notificaciones</h1><p>Avisos sobre tus pujas y subastas.</p></div>
        {lista.some(n => !n.leida) && <button className="btn btn--borde btn--pequeno" onClick={() => marcarLeidas()}>Marcar todas como leídas</button>}
      </div>
      {lista.length === 0 && <div className="tarjeta vacio"><p>No tienes notificaciones.</p></div>}
      {lista.map(n => {
        const [icono, fondo] = ESTILOS[n.tipo] || ['🔔', 'var(--tinta-suave)'];
        return (
          <div key={n.id} className={`noti ${n.leida ? '' : 'noti--nueva'}`}>
            <div className="noti__icono" style={{ background: fondo }}>{icono}</div>
            <div className="noti__texto"><strong>{n.tipo}</strong><p>{n.mensaje}</p><small>{fechaCorta(n.fecha)}</small></div>
            {!n.leida && <button className="btn btn--borde btn--pequeno" onClick={() => marcarLeidas(n.id)}>Marcar leída</button>}
          </div>
        );
      })}
    </>
  );
}
