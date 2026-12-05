/* =========================================================
   Contexto de datos: usuarios, productos, subastas, pujas
   y notificaciones. Guarda los cambios en el navegador.
   ========================================================= */
import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { borrarTodo, cargarDatos, guardarDatos, siguienteId } from '../datos/almacen';
import { crearDatosIniciales } from '../datos/datosIniciales';

const DatosContext = createContext(null);

/** Cierra las subastas vencidas, declara ganador y crea las notificaciones */
function cerrarVencidas(datos) {
  let cambio = false;
  const notificaciones = [...datos.notificaciones];
  const subastas = datos.subastas.map(s => {
    if (s.estado !== 'activa' || s.fin > Date.now()) return s;
    cambio = true;
    const mejor = datos.pujas.filter(p => p.idSubasta === s.id).sort((a, b) => b.monto - a.monto)[0];
    const producto = datos.productos.find(p => p.id === s.idProducto);
    const nueva = (idUsuario, tipo, mensaje) =>
      notificaciones.push({ id: siguienteId(notificaciones), idUsuario, tipo, mensaje, fecha: Date.now(), leida: false });
    if (mejor) nueva(mejor.idUsuario, 'Subasta ganada', `¡Ganaste la subasta de "${producto.nombre}"!`);
    nueva(producto.idVendedor, 'Subasta finalizada', `Tu subasta de "${producto.nombre}" finalizó.`);
    return { ...s, estado: 'finalizada', idGanador: mejor ? mejor.idUsuario : null };
  });
  return cambio ? { ...datos, subastas, notificaciones } : datos;
}

export function DatosProvider({ children }) {
  const [datos, setDatos] = useState(() => cerrarVencidas(cargarDatos()));

  // Cada vez que cambian los datos se guardan en el navegador
  useEffect(() => { guardarDatos(datos); }, [datos]);

  // Revisa cada 5 segundos si alguna subasta ya terminó
  useEffect(() => {
    const intervalo = setInterval(() => setDatos(d => cerrarVencidas(d)), 5000);
    return () => clearInterval(intervalo);
  }, []);

  /** Recibe una función que devuelve los datos modificados */
  const actualizar = useCallback(cambio => setDatos(d => cerrarVencidas(cambio(d))), []);

  const reiniciar = useCallback(() => {
    borrarTodo();
    setDatos(crearDatosIniciales());
  }, []);

  return (
    <DatosContext.Provider value={{ datos, actualizar, reiniciar }}>
      {children}
    </DatosContext.Provider>
  );
}

export const useDatos = () => useContext(DatosContext);
