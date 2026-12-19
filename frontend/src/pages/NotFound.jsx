import { Link } from 'react-router-dom';

/** Screen for addresses that do not exist */
export default function NotFound() {
  return (
    <div className="error-page card">
      <div className="code">404</div>
      <h1>Página no encontrada</h1>
      <p>La página que buscas no existe o fue movida.</p>
      <Link to="/" className="btn btn--primary">Ir al inicio</Link>
    </div>
  );
}
