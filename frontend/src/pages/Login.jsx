import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

/** Login (RF02) */
export default function Login() {
  const { user, login } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  if (user) return <Navigate to={user.role === 'admin' ? '/admin' : '/dashboard'} replace />;

  const handleSubmit = async event => {
    event.preventDefault();
    if (!email.trim() || !password) { setError('Escribe tu correo y tu contraseña.'); return; }
    setSending(true);
    const result = await login(email, password);
    setSending(false);
    if (result.error) { setError(result.error); return; }
    showToast(`¡Bienvenido, ${result.user.firstName}!`, 'success');
    navigate(result.user.role === 'admin' ? '/admin' : '/dashboard');
  };

  const fillTestAccount = testEmail => { setEmail(testEmail); setPassword('123456'); };

  return (
    <section className="card auth">
      <div className="auth__side">
        <h2>Bienvenido de nuevo</h2>
        <p>Inicia sesión para pujar, publicar productos y seguir tus subastas.</p>
        <ul><li>Pujas en tiempo real</li><li>Notificaciones al instante</li><li>Historial de tus subastas</li></ul>
      </div>
      <div className="auth__form">
        <h1>Iniciar sesión</h1>
        <p>Ingresa con tu correo y contraseña.</p>
        <form className="form" onSubmit={handleSubmit} noValidate>
          <div className="field">
            <label htmlFor="email">Correo electrónico</label>
            <input id="email" type="email" placeholder="tucorreo@ejemplo.com" value={email} onChange={e => setEmail(e.target.value)} />
          </div>
          <div className="field">
            <label htmlFor="password">Contraseña</label>
            <input id="password" type="password" placeholder="••••••" value={password} onChange={e => setPassword(e.target.value)} />
          </div>
          {error && <span className="error-message">{error}</span>}
          <button className="btn btn--primary btn--block" type="submit" disabled={sending}>{sending ? 'Validando…' : 'Entrar'}</button>
        </form>
        <p className="mt-1 centered">¿No tienes cuenta? <Link to="/register">Regístrate</Link></p>
        <div className="test-accounts">
          <strong>Cuentas de prueba</strong> (contraseña 123456):<br />
          Cliente: <button type="button" onClick={() => fillTestAccount('andres.rojas@correo.com')}>andres.rojas@correo.com</button><br />
          Administrador: <button type="button" onClick={() => fillTestAccount('laura.mendoza@correo.com')}>laura.mendoza@correo.com</button>
        </div>
      </div>
    </section>
  );
}
