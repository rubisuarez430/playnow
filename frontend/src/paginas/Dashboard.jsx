import { Link } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import ImagenProducto from '../componentes/ImagenProducto';
import TarjetaSubasta from '../componentes/TarjetaSubasta';

/** Tarjeta pequeña con una cifra del resumen */
function Estadistica({ icono, fondo, valor, texto }) {
  return (
    <div className="tarjeta estadistica">
      <div className="estadistica__icono" style={{ background: fondo }}>{icono}</div>
      <div><strong>{valor}</strong><span>{texto}</span></div>
    </div>
  );
}

/** Resumen de la actividad del cliente */
export default function Dashboard() {
  const { usuario } = useAuth();
  const { datos } = useDatos();

  const misProductos = datos.productos.filter(p => p.idVendedor === usuario.id).map(p => p.id);
  const misSubastas = datos.subastas.filter(s => misProductos.includes(s.idProducto));
  const misPujas = datos.pujas.filter(p => p.idUsuario === usuario.id);
  const ganadas = datos.subastas.filter(s => s.idGanador === usuario.id);
  const sinLeer = datos.notificaciones.filter(n => n.idUsuario === usuario.id && !n.leida).length;
  const participando = [...new Set(misPujas.map(p => p.idSubasta))]
    .map(id => datos.subastas.find(s => s.id === id))
    .filter(s => s && s.estado === 'activa');
  const sugerencias = datos.sugerencias.filter(sg => sg.idUsuario === usuario.id);

  return (
    <>
      <div className="tarjeta bienvenida">
        <div><h1>Hola, {usuario.nombres} 👋</h1><p className="texto-suave">Este es el resumen de tu actividad en PlayNow.</p></div>
        <Link to="/publicar" className="btn btn--primario">+ Publicar producto</Link>
      </div>
      <div className="rejilla rejilla--4">
        <Estadistica icono="🔨" fondo="var(--dorado-suave)" valor={misSubastas.length} texto="Subastas creadas" />
        <Estadistica icono="💰" fondo="var(--verde-suave)" valor={misPujas.length} texto="Pujas realizadas" />
        <Estadistica icono="🏆" fondo="var(--tinta-suave)" valor={ganadas.length} texto="Subastas ganadas" />
        <Estadistica icono="🔔" fondo="var(--rojo-suave)" valor={sinLeer} texto="Notificaciones sin leer" />
      </div>

      <section className="seccion mt-2">
        <div className="seccion__titulo"><h2>Subastas en las que participas</h2><Link to="/historial">Ver historial →</Link></div>
        {participando.length > 0
          ? <div className="rejilla rejilla--3">{participando.map(s => <TarjetaSubasta key={s.id} subasta={s} />)}</div>
          : <div className="tarjeta vacio"><p>Todavía no participas en ninguna subasta activa.</p><Link className="btn btn--dorado mt-1" to="/subastas">Explorar subastas</Link></div>}
      </section>

      {sugerencias.length > 0 && (
        <section className="seccion">
          <h2 style={{ marginBottom: '1rem' }}>Recomendado para ti ✨</h2>
          <div className="rejilla rejilla--2">
            {sugerencias.map(sg => {
              const producto = datos.productos.find(p => p.id === sg.idProducto);
              const subasta = datos.subastas.find(s => s.idProducto === sg.idProducto && s.estado === 'activa');
              if (!producto || !subasta) return null;
              return (
                <div key={sg.idProducto} className="tarjeta" style={{ display: 'flex', gap: '1rem', alignItems: 'center' }}>
                  <div style={{ width: 72, height: 72, flexShrink: 0, borderRadius: 12, overflow: 'hidden' }}>
                    <ImagenProducto categoria={producto.categoria} estilo={{ height: 72 }} />
                  </div>
                  <div style={{ flex: 1 }}><h3>{producto.nombre}</h3><small className="texto-suave">{sg.motivo}</small></div>
                  <Link to={`/subasta/${subasta.id}`} className="btn btn--borde btn--pequeno">Ver</Link>
                </div>
              );
            })}
          </div>
        </section>
      )}
    </>
  );
}
