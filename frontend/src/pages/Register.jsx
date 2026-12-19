import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

const EMPTY_FORM = { firstName: '', lastName: '', email: '', birthDate: '', password: '' };

/** Sign-up of new users (RF01 and RF03) */
export default function Register() {
  const { user, register } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  if (user) return <Navigate to="/dashboard" replace />;

  const handleChange = event => setForm({ ...form, [event.target.name]: event.target.value });

  const handleSubmit = async event => {
    event.preventDefault();
    const { firstName, lastName, email, birthDate, password } = form;
    if (!firstName.trim() || !lastName.trim() || !email.trim() || !birthDate) return setError('Completa todos los campos.');
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return setError('Escribe un correo válido.');
    if (password.length < 8 || !/[A-Za-z]/.test(password) || !/\d/.test(password)) {
      return setError('La contraseña debe tener mínimo 8 caracteres, con al menos una letra y un número.');
    }
    setSending(true);
    const message = await register({ firstName: firstName.trim(), lastName: lastName.trim(), email: email.trim(), birthDate, password });
    setSending(false);
    if (message) return setError(message);
    showToast('Cuenta creada con éxito.', 'success');
    navigate('/dashboard');
  };

  return (
    <section className="card auth">
      <div className="auth__side">
        <h2>Únete a PlayNow</h2>
        <p>Crea tu cuenta gratis y empieza a comprar y vender en subastas.</p>
        <ul><li>Publica productos sin costo</li><li>Puja desde el celular o el computador</li><li>Recibe recomendaciones personalizadas</li></ul>
      </div>
      <div className="auth__form">
        <h1>Crear cuenta</h1>
        <p>Completa tus datos para registrarte.</p>
        <form className="form" onSubmit={handleSubmit} noValidate>
          <div className="field-row">
            <div className="field"><label htmlFor="firstName">Nombres</label><input id="firstName" name="firstName" value={form.firstName} onChange={handleChange} /></div>
            <div className="field"><label htmlFor="lastName">Apellidos</label><input id="lastName" name="lastName" value={form.lastName} onChange={handleChange} /></div>
          </div>
          <div className="field"><label htmlFor="email">Correo electrónico</label><input id="email" name="email" type="email" value={form.email} onChange={handleChange} /></div>
          <div className="field"><label htmlFor="birthDate">Fecha de nacimiento</label><input id="birthDate" name="birthDate" type="date" value={form.birthDate} onChange={handleChange} /></div>
          <div className="field"><label htmlFor="password">Contraseña</label><input id="password" name="password" type="password" value={form.password} onChange={handleChange} /><small>Mínimo 8 caracteres, con letras y números.</small></div>
          {error && <span className="error-message">{error}</span>}
          <button className="btn btn--gold btn--block" type="submit" disabled={sending}>{sending ? 'Creando cuenta…' : 'Crear cuenta'}</button>
        </form>
        <p className="mt-1 centered">¿Ya tienes cuenta? <Link to="/login">Inicia sesión</Link></p>
      </div>
    </section>
  );
}
