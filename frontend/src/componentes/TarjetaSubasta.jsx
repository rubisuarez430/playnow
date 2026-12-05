import { Link } from 'react-router-dom';
import { useDatos } from '../contexto/DatosContext';
import { NOMBRES_CATEGORIA } from '../datos/datosIniciales';
import { moneda } from '../utilidades/formato';
import ImagenProducto from './ImagenProducto';
import Insignia from './Insignia';
import Temporizador from './Temporizador';

/** Tarjeta con el resumen de una subasta (se reutiliza en varias pantallas) */
export default function TarjetaSubasta({ subasta }) {
  const { datos } = useDatos();
  const producto = datos.productos.find(p => p.id === subasta.idProducto);
  if (!producto) return null;

  return (
    <article className="tarjeta subasta-card">
      <div style={{ position: 'relative' }}>
        <ImagenProducto categoria={producto.categoria} />
        <span className="insignia-flotante"><Insignia subasta={subasta} /></span>
      </div>
      <div className="subasta-card__cuerpo">
        <span className="texto-suave" style={{ fontSize: '.8rem' }}>{NOMBRES_CATEGORIA[producto.categoria]}</span>
        <h3>{producto.nombre}</h3>
        <div className="subasta-card__precio">
          <small>{subasta.estado === 'activa' ? 'Puja actual' : 'Precio final'}</small>
          {moneda(subasta.precioActual)}
        </div>
        <div className="subasta-card__pie">
          <Temporizador fin={subasta.fin} />
          <Link to={`/subasta/${subasta.id}`} className="btn btn--primario btn--pequeno">Ver subasta</Link>
        </div>
      </div>
    </article>
  );
}
