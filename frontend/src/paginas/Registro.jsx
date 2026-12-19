import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useAvisos } from '../contexto/AvisosContext';

const FORMULARIO_VACIO = { nombres: '', apellidos: '', correo: '', fechaNacimiento: '', contrasena: '' };

/** Registro de usuarios nuevos (RF01 y RF03) */
export default function Registro() {
  const { usuario, registrar } = useAuth();
  const { aviso } = useAvisos();
  const navegar = useNavigate();
  const [formulario, setFormulario] = useState(FORMULARIO_VACIO);
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  if (usuario) return <Navigate to="/dashboard" replace />;

  const cambiarCampo = evento => setFormulario({ ...formulario, [evento.target.name]: evento.target.value });

  const manejarEnvio = async evento => {
    evento.preventDefault();
    const { nombres, apellidos, correo, fechaNacimiento, contrasena } = formulario;
    if (!nombres.trim() || !apellidos.trim() || !correo.trim() || !fechaNacimiento) return setError('Completa todos los campos.');
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo)) return setError('Escribe un correo válido.');
    if (contrasena.length < 8 || !/[A-Za-z]/.test(contrasena) || !/\d/.test(contrasena)) {
      return setError('La contraseña debe tener mínimo 8 caracteres, con al menos una letra y un número.');
    }
    setEnviando(true);
    const mensaje = await registrar({ nombres: nombres.trim(), apellidos: apellidos.trim(), correo: correo.trim(), fechaNacimiento, contrasena });
    setEnviando(false);
    if (mensaje) return setError(mensaje);
    aviso('Cuenta creada con éxito.', 'exito');
    navegar('/dashboard');
  };

  return (
    <section className="tarjeta auth">
      <div className="auth__lado">
        <h2>Únete a PlayNow</h2>
        <p>Crea tu cuenta gratis y empieza a comprar y vender en subastas.</p>
        <ul><li>Publica productos sin costo</li><li>Puja desde el celular o el computador</li><li>Recibe recomendaciones personalizadas</li></ul>
      </div>
      <div className="auth__form">
        <h1>Crear cuenta</h1>
        <p>Completa tus datos para registrarte.</p>
        <form className="formulario" onSubmit={manejarEnvio} noValidate>
          <div className="fila-campos">
            <div className="campo"><label htmlFor="nombres">Nombres</label><input id="nombres" name="nombres" value={formulario.nombres} onChange={cambiarCampo} /></div>
            <div className="campo"><label htmlFor="apellidos">Apellidos</label><input id="apellidos" name="apellidos" value={formulario.apellidos} onChange={cambiarCampo} /></div>
          </div>
          <div className="campo"><label htmlFor="correo">Correo electrónico</label><input id="correo" name="correo" type="email" value={formulario.correo} onChange={cambiarCampo} /></div>
          <div className="campo"><label htmlFor="fechaNacimiento">Fecha de nacimiento</label><input id="fechaNacimiento" name="fechaNacimiento" type="date" value={formulario.fechaNacimiento} onChange={cambiarCampo} /></div>
          <div className="campo"><label htmlFor="contrasena">Contraseña</label><input id="contrasena" name="contrasena" type="password" value={formulario.contrasena} onChange={cambiarCampo} /><small>Mínimo 8 caracteres, con letras y números.</small></div>
          {error && <span className="mensaje-error">{error}</span>}
          <button className="btn btn--dorado btn--bloque" type="submit" disabled={enviando}>{enviando ? 'Creando cuenta…' : 'Crear cuenta'}</button>
        </form>
        <p className="mt-1 centrado">¿Ya tienes cuenta? <Link to="/login">Inicia sesión</Link></p>
      </div>
    </section>
  );
}
