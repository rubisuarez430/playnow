import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import { useAvisos } from '../contexto/AvisosContext';
import { aFechaApi } from '../datos/mapeo';
import { moneda } from '../utilidades/formato';

/** Fecha y hora (más los minutos indicados) en el formato que usa el campo datetime-local */
const fechaLocal = (minutos = 0) =>
  new Date(Date.now() + minutos * 60000 - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 16);

/** Formulario para crear una subasta a partir de un producto propio (RF05) */
export default function CrearSubasta() {
  const { usuario } = useAuth();
  const { datos, acciones } = useDatos();
  const { aviso } = useAvisos();
  const navegar = useNavigate();
  const [subasta, setSubasta] = useState({ idProducto: '', inicio: fechaLocal(2), fin: fechaLocal(2 + 7 * 24 * 60), incremento: '10000' });
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  // Solo se muestran los productos propios que no tienen una subasta activa
  const ocupados = datos.subastas.filter(s => s.estado === 'activa').map(s => s.idProducto);
  const disponibles = datos.productos.filter(p => p.idVendedor === usuario.id && !ocupados.includes(p.id));

  const cambiarCampo = e => setSubasta({ ...subasta, [e.target.name]: e.target.value });

  const manejarEnvio = async evento => {
    evento.preventDefault();
    const inicio = new Date(subasta.inicio).getTime();
    const fin = new Date(subasta.fin).getTime();
    const incremento = Number(subasta.incremento);
    if (!subasta.idProducto) return setError('Selecciona un producto.');
    if (!inicio || !fin || fin <= inicio) return setError('La fecha de finalización debe ser posterior a la de inicio.');
    if (fin <= Date.now()) return setError('La fecha de finalización debe estar en el futuro.');
    if (!incremento || incremento < 1000) return setError('El incremento mínimo debe ser de al menos $1.000.');
    setError('');
    setEnviando(true);
    try {
      const creada = await acciones.crearSubasta({
        idProducto: Number(subasta.idProducto), fechaInicio: aFechaApi(subasta.inicio),
        fechaFin: aFechaApi(subasta.fin), incrementoMinimo: incremento
      });
      aviso('Subasta creada con éxito.', 'exito');
      navegar(`/subasta/${creada.idSubasta}`);
    } catch (e) {
      setError(e.message);
      setEnviando(false);
    }
  };

  return (
    <>
      <div className="encabezado-pagina"><h1>Crear subasta</h1><p>Elige uno de tus productos y define las reglas de la subasta.</p></div>
      <div className="tarjeta" style={{ maxWidth: 720 }}>
        {disponibles.length === 0 ? (
          <div className="vacio"><p>No tienes productos disponibles para subastar.</p><Link to="/publicar" className="btn btn--dorado mt-1">Publicar un producto</Link></div>
        ) : (
          <form className="formulario" onSubmit={manejarEnvio} noValidate>
            <div className="campo">
              <label htmlFor="idProducto">Producto</label>
              <select id="idProducto" name="idProducto" value={subasta.idProducto} onChange={cambiarCampo}>
                <option value="">Selecciona un producto</option>
                {disponibles.map(p => <option key={p.id} value={p.id}>{p.nombre} — {moneda(p.precioInicial)}</option>)}
              </select>
              <small>Solo aparecen tus productos que no tienen una subasta activa.</small>
            </div>
            <div className="fila-campos">
              <div className="campo"><label htmlFor="inicio">Fecha de inicio</label><input id="inicio" name="inicio" type="datetime-local" value={subasta.inicio} onChange={cambiarCampo} /></div>
              <div className="campo"><label htmlFor="fin">Fecha de finalización</label><input id="fin" name="fin" type="datetime-local" value={subasta.fin} onChange={cambiarCampo} /></div>
            </div>
            <div className="campo"><label htmlFor="incremento">Incremento mínimo por puja (COP)</label><input id="incremento" name="incremento" type="number" min="1000" step="1000" value={subasta.incremento} onChange={cambiarCampo} /></div>
            {error && <span className="mensaje-error">{error}</span>}
            <small className="texto-suave">La subasta debe durar entre 1 hora y 30 días.</small>
            <button className="btn btn--primario" type="submit" disabled={enviando}>{enviando ? 'Creando…' : 'Crear subasta'}</button>
          </form>
        )}
      </div>
    </>
  );
}
