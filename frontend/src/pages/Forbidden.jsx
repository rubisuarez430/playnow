import { Link } from 'react-router-dom';

/** Restricted access screen for users without permission */
export default function Forbidden() {
  return (
    <div className="error-page card">
      <div className="code">403</div>
      <h1>Acceso restringido</h1>
      <p>Esta sección es solo para administradores. Si crees que es un error, comunícate con el equipo de PlayNow.</p>
      <Link to="/dashboard" className="btn btn--primary">Volver a mi dashboard</Link>
    </div>
  );
}
