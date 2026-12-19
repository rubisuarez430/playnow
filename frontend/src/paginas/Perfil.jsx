import { useState } from 'react';
import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import { useAvisos } from '../contexto/AvisosContext';
import { nombreCompleto } from '../utilidades/formato';

/** Datos del usuario conectado y formulario para editarlos */
export default function Perfil() {
  const { usuario } = useAuth();
  const { acciones } = useDatos();
  const { aviso } = useAvisos();
  const [nombres, setNombres] = useState(usuario.nombres);
  const [apellidos, setApellidos] = useState(usuario.apellidos);

  const manejarEnvio = async evento => {
    evento.preventDefault();
    if (!nombres.trim() || !apellidos.trim()) return aviso('Los nombres y apellidos son obligatorios.', 'error');
    try {
      await acciones.actualizarUsuario(usuario.id, { nombres: nombres.trim(), apellidos: apellidos.trim() });
      aviso('Datos actualizados.', 'exito');
    } catch (e) {
      aviso(e.message, 'error');
    }
  };

  return (
    <>
      <div className="encabezado-pagina"><h1>Mi perfil</h1></div>
      <div className="rejilla rejilla--2">
        <div className="tarjeta">
          <div className="perfil-cabecera">
            <div className="avatar">{usuario.nombres[0]}{usuario.apellidos[0]}</div>
            <div>
              <h2>{nombreCompleto(usuario)}</h2>
              <span className={`insignia ${usuario.rol === 'admin' ? 'insignia--admin' : 'insignia--activa'}`}>{usuario.rol === 'admin' ? 'Administrador' : 'Cliente'}</span>
            </div>
          </div>
          <dl className="datos-lista">
            <dt>Correo</dt><dd>{usuario.correo}</dd>
            <dt>Nacimiento</dt><dd>{usuario.fechaNacimiento}</dd>
            <dt>Estado</dt><dd>{usuario.bloqueado ? 'Bloqueado' : 'Activo'}</dd>
          </dl>
        </div>
        <div className="tarjeta">
          <h3>Editar datos</h3>
          <form className="formulario mt-1" onSubmit={manejarEnvio} noValidate>
            <div className="campo"><label htmlFor="nombres">Nombres</label><input id="nombres" value={nombres} onChange={e => setNombres(e.target.value)} /></div>
            <div className="campo"><label htmlFor="apellidos">Apellidos</label><input id="apellidos" value={apellidos} onChange={e => setApellidos(e.target.value)} /></div>
            <button className="btn btn--primario" type="submit">Guardar cambios</button>
          </form>
        </div>
      </div>
    </>
  );
}
