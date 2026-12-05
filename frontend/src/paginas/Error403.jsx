import { Link } from 'react-router-dom';

/** Pantalla de acceso restringido para usuarios sin permiso */
export default function Error403() {
  return (
    <div className="pagina-error tarjeta">
      <div className="codigo">403</div>
      <h1>Acceso restringido</h1>
      <p>Esta sección es solo para administradores. Si crees que es un error, comunícate con el equipo de PlayNow.</p>
      <Link to="/dashboard" className="btn btn--primario">Volver a mi dashboard</Link>
    </div>
  );
}
