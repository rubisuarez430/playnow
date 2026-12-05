import { Link } from 'react-router-dom';

/** Pantalla para direcciones que no existen */
export default function Error404() {
  return (
    <div className="pagina-error tarjeta">
      <div className="codigo">404</div>
      <h1>Página no encontrada</h1>
      <p>La página que buscas no existe o fue movida.</p>
      <Link to="/" className="btn btn--primario">Ir al inicio</Link>
    </div>
  );
}
