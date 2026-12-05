import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import { fechaCorta, moneda } from '../utilidades/formato';
import Insignia from '../componentes/Insignia';
import TablaDatos from '../componentes/TablaDatos';

/** Historial de subastas creadas, ganadas y perdidas (RF09) */
export default function Historial() {
  const { usuario } = useAuth();
  const { datos } = useDatos();
  const [pestana, setPestana] = useState('creadas');

  const misProductos = datos.productos.filter(p => p.idVendedor === usuario.id).map(p => p.id);
  const participadas = [...new Set(datos.pujas.filter(p => p.idUsuario === usuario.id).map(p => p.idSubasta))]
    .map(id => datos.subastas.find(s => s.id === id)).filter(Boolean);
  const listas = {
    creadas: datos.subastas.filter(s => misProductos.includes(s.idProducto)),
    ganadas: participadas.filter(s => s.estado === 'finalizada' && s.idGanador === usuario.id),
    perdidas: participadas.filter(s => s.estado === 'finalizada' && s.idGanador !== usuario.id)
  };

  const filas = listas[pestana].map(s => {
    const producto = datos.productos.find(p => p.id === s.idProducto);
    const miMejor = datos.pujas.filter(p => p.idSubasta === s.id && p.idUsuario === usuario.id).reduce((m, p) => Math.max(m, p.monto), 0);
    return {
      clave: s.id,
      celdas: [<Link to={`/subasta/${s.id}`}>{producto?.nombre}</Link>, <Insignia subasta={s} />, moneda(s.precioActual), miMejor ? moneda(miMejor) : '—', fechaCorta(s.fin)]
    };
  });

  return (
    <>
      <div className="encabezado-pagina"><h1>Historial</h1><p>Consulta las subastas que creaste, ganaste o perdiste.</p></div>
      <div className="tarjeta">
        <div className="pestanas" role="tablist">
          {[['creadas', 'Creadas'], ['ganadas', 'Ganadas'], ['perdidas', 'Perdidas']].map(([clave, texto]) => (
            <button key={clave} role="tab" className={`pestana ${pestana === clave ? 'activa' : ''}`} onClick={() => setPestana(clave)}>
              {texto} ({listas[clave].length})
            </button>
          ))}
        </div>
        <TablaDatos columnas={['Producto', 'Estado', 'Precio actual/final', 'Mi mejor puja', 'Cierre']} filas={filas} vacio="No hay subastas en esta sección." />
      </div>
    </>
  );
}
