import { useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { useData } from '../context/DataContext';
import { useToast } from '../context/ToastContext';
import { fullName } from '../utils/format';

/** Logged-in user's data and a form to edit it */
export default function Profile() {
  const { user } = useAuth();
  const { actions } = useData();
  const { showToast } = useToast();
  const [firstName, setFirstName] = useState(user.firstName);
  const [lastName, setLastName] = useState(user.lastName);

  const handleSubmit = async event => {
    event.preventDefault();
    if (!firstName.trim() || !lastName.trim()) return showToast('Los nombres y apellidos son obligatorios.', 'error');
    try {
      await actions.updateUser(user.id, { firstName: firstName.trim(), lastName: lastName.trim() });
      showToast('Datos actualizados.', 'success');
    } catch (e) {
      showToast(e.message, 'error');
    }
  };

  return (
    <>
      <div className="page-header"><h1>Mi perfil</h1></div>
      <div className="grid grid--2">
        <div className="card">
          <div className="profile-header">
            <div className="avatar">{user.firstName[0]}{user.lastName[0]}</div>
            <div>
              <h2>{fullName(user)}</h2>
              <span className={`badge ${user.role === 'admin' ? 'badge--admin' : 'badge--active'}`}>{user.role === 'admin' ? 'Administrador' : 'Cliente'}</span>
            </div>
          </div>
          <dl className="details-list">
            <dt>Correo</dt><dd>{user.email}</dd>
            <dt>Nacimiento</dt><dd>{user.birthDate}</dd>
            <dt>Estado</dt><dd>{user.blocked ? 'Bloqueado' : 'Activo'}</dd>
          </dl>
        </div>
        <div className="card">
          <h3>Editar datos</h3>
          <form className="form mt-1" onSubmit={handleSubmit} noValidate>
            <div className="field"><label htmlFor="firstName">Nombres</label><input id="firstName" value={firstName} onChange={e => setFirstName(e.target.value)} /></div>
            <div className="field"><label htmlFor="lastName">Apellidos</label><input id="lastName" value={lastName} onChange={e => setLastName(e.target.value)} /></div>
            <button className="btn btn--primary" type="submit">Guardar cambios</button>
          </form>
        </div>
      </div>
    </>
  );
}
