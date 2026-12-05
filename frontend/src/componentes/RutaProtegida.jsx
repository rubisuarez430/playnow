import { Navigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';

/**
 * Protege una pantalla: si no hay sesión lleva al login y,
 * si el rol no corresponde, muestra acceso restringido (RF13).
 */
export default function RutaProtegida({ rol, children }) {
  const { usuario } = useAuth();
  if (!usuario) return <Navigate to="/login" replace />;
  if (rol && usuario.rol !== rol) return <Navigate to={rol === 'admin' ? '/403' : '/admin'} replace />;
  return children;
}
