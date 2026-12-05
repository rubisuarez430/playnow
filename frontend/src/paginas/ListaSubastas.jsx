import { useState } from 'react';
import { useDatos } from '../contexto/DatosContext';
import { NOMBRES_CATEGORIA } from '../datos/datosIniciales';
import TarjetaSubasta from '../componentes/TarjetaSubasta';

/** Lista de subastas con buscador y filtros */
export default function ListaSubastas() {
  const { datos } = useDatos();
  const [texto, setTexto] = useState('');
  const [categoria, setCategoria] = useState('');
  const [estado, setEstado] = useState('activa');

  const lista = datos.subastas.filter(s => {
    const producto = datos.productos.find(p => p.id === s.idProducto);
    return producto
      && (!estado || s.estado === estado)
      && (!categoria || producto.categoria === categoria)
      && producto.nombre.toLowerCase().includes(texto.toLowerCase());
  }).sort((a, b) => a.fin - b.fin);

  return (
    <>
      <div className="encabezado-pagina"><h1>Subastas</h1><p>Encuentra productos y puja antes de que termine el tiempo.</p></div>
      <div className="filtros">
        <input type="search" placeholder="Buscar por nombre..." aria-label="Buscar subasta" value={texto} onChange={e => setTexto(e.target.value)} />
        <select aria-label="Filtrar por categoría" value={categoria} onChange={e => setCategoria(e.target.value)}>
          <option value="">Todas las categorías</option>
          {Object.entries(NOMBRES_CATEGORIA).map(([clave, nombre]) => <option key={clave} value={clave}>{nombre}</option>)}
        </select>
        <select aria-label="Filtrar por estado" value={estado} onChange={e => setEstado(e.target.value)}>
          <option value="activa">Activas</option>
          <option value="finalizada">Finalizadas</option>
          <option value="">Todas</option>
        </select>
      </div>
      <div className="rejilla rejilla--3">
        {lista.length > 0
          ? lista.map(s => <TarjetaSubasta key={s.id} subasta={s} />)
          : <div className="tarjeta vacio" style={{ gridColumn: '1/-1' }}><p>No se encontraron subastas con esos filtros.</p></div>}
      </div>
    </>
  );
}
