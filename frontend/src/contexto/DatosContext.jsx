/* =========================================================
   Contexto de datos: consume la API REST de PlayNow y comparte
   usuarios, productos, subastas, pujas, notificaciones y
   sugerencias con todos los componentes.
   ========================================================= */
import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { api, URL_API } from '../api/cliente';
import { guardarSesion, leerSesion } from '../datos/almacen';
import {
  mapearNotificacion, mapearProducto, mapearPuja, mapearSubasta, mapearSugerencia, mapearUsuario
} from '../datos/mapeo';

const DatosContext = createContext(null);
const DATOS_VACIOS = { usuarios: [], productos: [], subastas: [], pujas: [], notificaciones: [], sugerencias: [] };
const INTERVALO_ACTUALIZACION = 15000;

/** Pantalla que se muestra mientras se conecta con la API o si la conexión falla */
function PantallaConexion({ error, onReintentar }) {
  return (
    <div style={{ minHeight: '100vh', display: 'grid', placeItems: 'center', padding: '2rem' }}>
      <div className="tarjeta" style={{ maxWidth: 460, textAlign: 'center' }}>
        <h2>{error ? 'No pudimos conectar con PlayNow' : 'Conectando con PlayNow…'}</h2>
        <p className="mt-1 texto-suave">
          {error || 'Estamos cargando las subastas. La primera vez puede tardar hasta un minuto mientras el servidor se activa.'}
        </p>
        {error && <button className="btn btn--primario mt-1" onClick={onReintentar}>Reintentar</button>}
        <p className="mt-1 texto-suave" style={{ fontSize: '.8rem' }}>Servidor: {URL_API || window.location.origin}</p>
      </div>
    </div>
  );
}

export function DatosProvider({ children }) {
  const [datos, setDatos] = useState(DATOS_VACIOS);
  const [estado, setEstado] = useState('cargando'); // cargando | listo | error
  const [errorCarga, setErrorCarga] = useState('');
  const [idSesion, setIdSesion] = useState(() => leerSesion()?.idUsuario ?? null);
  const sesionRef = useRef(idSesion);

  /** Pide todos los datos a la API y los guarda en el estado */
  const recargar = useCallback(async () => {
    const id = sesionRef.current;
    const [usuarios, productos, subastas, pujas, notificaciones, sugerencias] = await Promise.all([
      api.usuarios(), api.productos(), api.subastas(), api.pujas(),
      id ? api.notificaciones(id).catch(() => []) : [],
      id ? api.sugerencias(id).catch(() => []) : []
    ]);
    setDatos({
      usuarios: usuarios.map(mapearUsuario),
      productos: productos.map(mapearProducto),
      subastas: subastas.map(mapearSubasta),
      pujas: pujas.map(mapearPuja),
      notificaciones: notificaciones.map(mapearNotificacion),
      sugerencias: sugerencias.map(mapearSugerencia)
    });
  }, []);

  const cargarInicial = useCallback(() => {
    setEstado('cargando');
    recargar()
      .then(() => setEstado('listo'))
      .catch(e => { setErrorCarga(e.message); setEstado('error'); });
  }, [recargar]);

  useEffect(() => { cargarInicial(); }, [cargarInicial]);

  // Actualiza los datos cada 15 segundos para ver las pujas de otros usuarios
  useEffect(() => {
    const intervalo = setInterval(() => recargar().catch(() => {}), INTERVALO_ACTUALIZACION);
    return () => clearInterval(intervalo);
  }, [recargar]);

  /** Guarda la sesión (o la cierra con null) y recarga los datos del usuario */
  const abrirSesion = useCallback(async id => {
    sesionRef.current = id;
    guardarSesion(id);
    setIdSesion(id);
    await recargar();
  }, [recargar]);

  /** Ejecuta una acción en la API y luego actualiza los datos */
  const ejecutar = useCallback(async accion => {
    const resultado = await accion();
    await recargar();
    return resultado;
  }, [recargar]);

  const acciones = useMemo(() => ({
    publicarProducto: producto => ejecutar(() => api.publicarProducto(producto)),
    eliminarProducto: id => ejecutar(() => api.eliminarProducto(id)),
    crearSubasta: subasta => ejecutar(() => api.crearSubasta(subasta)),
    cerrarSubasta: id => ejecutar(() => api.cerrarSubasta(id)),
    pujar: (idSubasta, idUsuario, monto) => ejecutar(() => api.pujar(idSubasta, idUsuario, monto)),
    actualizarUsuario: (id, cambios) => ejecutar(() => api.actualizarUsuario(id, cambios)),
    cambiarBloqueo: id => ejecutar(() => api.cambiarBloqueo(id)),
    marcarNotificacionLeida: id => ejecutar(() => api.marcarNotificacionLeida(id)),
    marcarTodasLeidas: idUsuario => ejecutar(() => api.marcarTodasLeidas(idUsuario))
  }), [ejecutar]);

  if (estado !== 'listo') {
    return <PantallaConexion error={estado === 'error' ? errorCarga : ''} onReintentar={cargarInicial} />;
  }

  return (
    <DatosContext.Provider value={{ datos, recargar, acciones, idSesion, abrirSesion }}>
      {children}
    </DatosContext.Provider>
  );
}

export const useDatos = () => useContext(DatosContext);
