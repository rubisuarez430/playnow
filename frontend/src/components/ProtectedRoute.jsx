import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/**
 * Protects a screen: without a session it redirects to login and,
 * when the role does not match, to the restricted page (RF13).
 */
export default function ProtectedRoute({ role, children }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (role && user.role !== role) return <Navigate to={role === 'admin' ? '/403' : '/admin'} replace />;
  return children;
}
