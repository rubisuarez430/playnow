import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useAvisos } from '../contexto/AvisosContext';

/** Inicio de sesión (RF02) */
export default function Login() {
  const { usuario, iniciarSesion } = useAuth();
  const { aviso } = useAvisos();
  const navegar = useNavigate();
  const [correo, setCorreo] = useState('');
  const [contrasena, setContrasena] = useState('');
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  if (usuario) return <Navigate to={usuario.rol === 'admin' ? '/admin' : '/dashboard'} replace />;

  const manejarEnvio = async evento => {
    evento.preventDefault();
    if (!correo.trim() || !contrasena) { setError('Escribe tu correo y tu contraseña.'); return; }
    setEnviando(true);
    const resultado = await iniciarSesion(correo, contrasena);
    setEnviando(false);
    if (resultado.error) { setError(resultado.error); return; }
    aviso(`¡Bienvenido, ${resultado.usuario.nombres}!`, 'exito');
    navegar(resultado.usuario.rol === 'admin' ? '/admin' : '/dashboard');
  };

  const usarCuentaPrueba = correoPrueba => { setCorreo(correoPrueba); setContrasena('123456'); };

  return (
    <section className="tarjeta auth">
      <div className="auth__lado">
        <h2>Bienvenido de nuevo</h2>
        <p>Inicia sesión para pujar, publicar productos y seguir tus subastas.</p>
        <ul><li>Pujas en tiempo real</li><li>Notificaciones al instante</li><li>Historial de tus subastas</li></ul>
      </div>
      <div className="auth__form">
        <h1>Iniciar sesión</h1>
        <p>Ingresa con tu correo y contraseña.</p>
        <form className="formulario" onSubmit={manejarEnvio} noValidate>
          <div className="campo">
            <label htmlFor="correo">Correo electrónico</label>
            <input id="correo" type="email" placeholder="tucorreo@ejemplo.com" value={correo} onChange={e => setCorreo(e.target.value)} />
          </div>
          <div className="campo">
            <label htmlFor="contrasena">Contraseña</label>
            <input id="contrasena" type="password" placeholder="••••••" value={contrasena} onChange={e => setContrasena(e.target.value)} />
          </div>
          {error && <span className="mensaje-error">{error}</span>}
          <button className="btn btn--primario btn--bloque" type="submit" disabled={enviando}>{enviando ? 'Validando…' : 'Entrar'}</button>
        </form>
        <p className="mt-1 centrado">¿No tienes cuenta? <Link to="/registro">Regístrate</Link></p>
        <div className="cuentas-prueba">
          <strong>Cuentas de prueba</strong> (contraseña 123456):<br />
          Cliente: <button type="button" onClick={() => usarCuentaPrueba('andres.rojas@correo.com')}>andres.rojas@correo.com</button><br />
          Administrador: <button type="button" onClick={() => usarCuentaPrueba('laura.mendoza@correo.com')}>laura.mendoza@correo.com</button>
        </div>
      </div>
    </section>
  );
}
