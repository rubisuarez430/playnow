import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import { useAvisos } from '../contexto/AvisosContext';

/** Menú superior: cambia según el rol del usuario conectado */
export default function BarraNavegacion() {
  const { usuario, cerrarSesion } = useAuth();
  const { datos } = useDatos();
  const { aviso } = useAvisos();
  const navegar = useNavigate();
  const [abierto, setAbierto] = useState(false);

  const sinLeer = usuario ? datos.notificaciones.filter(n => n.idUsuario === usuario.id && !n.leida).length : 0;
  const claseEnlace = ({ isActive }) => (isActive ? 'activo' : '');
  const cerrarMenu = () => setAbierto(false);

  const manejarSalir = () => {
    cerrarSesion();
    aviso('Sesión cerrada.');
    navegar('/');
  };

  return (
    <header className="barra">
      <div className="barra__contenido">
        <Link to="/" className="marca" aria-label="Ir al inicio">
          <img src={`${import.meta.env.BASE_URL}logo.svg`} alt="" width="34" height="34" />
          <span>Play<strong>Now</strong></span>
        </Link>
        <button className="barra__menu-btn" aria-label="Abrir menú" aria-expanded={abierto} onClick={() => setAbierto(!abierto)}>
          <span></span><span></span><span></span>
        </button>
        <nav className={`barra__nav ${abierto ? 'abierto' : ''}`} aria-label="Menú principal" onClick={cerrarMenu}>
          {!usuario && (
            <>
              <NavLink to="/" end className={claseEnlace}>Inicio</NavLink>
              <NavLink to="/subastas" className={claseEnlace}>Subastas</NavLink>
              <NavLink to="/login" className={claseEnlace}>Iniciar sesión</NavLink>
              <Link to="/registro" className="btn btn--dorado btn--pequeno">Registrarse</Link>
            </>
          )}
          {usuario?.rol === 'cliente' && (
            <>
              <NavLink to="/dashboard" className={claseEnlace}>Dashboard</NavLink>
              <NavLink to="/subastas" className={claseEnlace}>Subastas</NavLink>
              <NavLink to="/publicar" className={claseEnlace}>Publicar</NavLink>
              <NavLink to="/crear-subasta" className={claseEnlace}>Crear subasta</NavLink>
              <NavLink to="/historial" className={claseEnlace}>Historial</NavLink>
              <NavLink to="/notificaciones" className={claseEnlace}>
                Notificaciones{sinLeer > 0 && <span className="contador-noti">{sinLeer}</span>}
              </NavLink>
              <NavLink to="/perfil" className={claseEnlace}>Perfil</NavLink>
              <span className="rol-chip">Cliente</span>
            </>
          )}
          {usuario?.rol === 'admin' && (
            <>
              <NavLink to="/admin" className={claseEnlace}>Panel de administración</NavLink>
              <NavLink to="/subastas" className={claseEnlace}>Subastas</NavLink>
              <NavLink to="/perfil" className={claseEnlace}>Perfil</NavLink>
              <span className="rol-chip rol-chip--admin">Admin</span>
            </>
          )}
          {usuario && <button className="btn-salir" onClick={manejarSalir}>Cerrar sesión</button>}
        </nav>
      </div>
    </header>
  );
}
