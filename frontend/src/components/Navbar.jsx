import { useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useData } from '../context/DataContext';
import { useToast } from '../context/ToastContext';

/** Top menu: changes according to the logged-in user's role */
export default function Navbar() {
  const { user, logout } = useAuth();
  const { data } = useData();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);

  const unread = user ? data.notifications.filter(n => n.userId === user.id && !n.read).length : 0;
  const linkClass = ({ isActive }) => (isActive ? 'active' : '');
  const closeMenu = () => setOpen(false);

  const handleLogout = () => {
    logout();
    showToast('Sesión cerrada.');
    navigate('/');
  };

  return (
    <header className="navbar">
      <div className="navbar__content">
        <Link to="/" className="brand" aria-label="Ir al inicio">
          <img src={`${import.meta.env.BASE_URL}logo.svg`} alt="" width="34" height="34" />
          <span>Play<strong>Now</strong></span>
        </Link>
        <button className="navbar__menu-btn" aria-label="Abrir menú" aria-expanded={open} onClick={() => setOpen(!open)}>
          <span></span><span></span><span></span>
        </button>
        <nav className={`navbar__nav ${open ? 'open' : ''}`} aria-label="Menú principal" onClick={closeMenu}>
          {!user && (
            <>
              <NavLink to="/" end className={linkClass}>Inicio</NavLink>
              <NavLink to="/auctions" className={linkClass}>Subastas</NavLink>
              <NavLink to="/login" className={linkClass}>Iniciar sesión</NavLink>
              <Link to="/register" className="btn btn--gold btn--small">Registrarse</Link>
            </>
          )}
          {user?.role === 'client' && (
            <>
              <NavLink to="/dashboard" className={linkClass}>Dashboard</NavLink>
              <NavLink to="/auctions" className={linkClass}>Subastas</NavLink>
              <NavLink to="/publish" className={linkClass}>Publicar</NavLink>
              <NavLink to="/create-auction" className={linkClass}>Crear subasta</NavLink>
              <NavLink to="/history" className={linkClass}>Historial</NavLink>
              <NavLink to="/notifications" className={linkClass}>
                Notificaciones{unread > 0 && <span className="badge-count">{unread}</span>}
              </NavLink>
              <NavLink to="/profile" className={linkClass}>Perfil</NavLink>
              <span className="role-chip">Cliente</span>
            </>
          )}
          {user?.role === 'admin' && (
            <>
              <NavLink to="/admin" className={linkClass}>Panel de administración</NavLink>
              <NavLink to="/auctions" className={linkClass}>Subastas</NavLink>
              <NavLink to="/profile" className={linkClass}>Perfil</NavLink>
              <span className="role-chip role-chip--admin">Admin</span>
            </>
          )}
          {user && <button className="btn-logout" onClick={handleLogout}>Cerrar sesión</button>}
        </nav>
      </div>
    </header>
  );
}
