/* =========================================================
   Contexto de autenticación: usuario conectado y su rol.
   El registro y el inicio de sesión se validan en la API.
   ========================================================= */
import { createContext, useContext } from 'react';
import { api } from '../api/cliente';
import { mapearUsuario } from '../datos/mapeo';
import { useDatos } from './DatosContext';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const { datos, idSesion, abrirSesion } = useDatos();
  const usuario = datos.usuarios.find(u => u.id === idSesion) || null;

  /** Valida correo y contraseña en la API; devuelve { error } o { usuario } */
  const iniciarSesion = async (correo, contrasena) => {
    try {
      const respuesta = await api.login(correo.trim(), contrasena);
      const conectado = mapearUsuario(respuesta.usuario);
      await abrirSesion(conectado.id);
      return { usuario: conectado };
    } catch (e) {
      return { error: e.message };
    }
  };

  /** Registra un cliente nuevo (RF01); la API valida que el correo no exista (RF03) */
  const registrar = async nuevo => {
    try {
      const creado = await api.registrar(nuevo);
      await abrirSesion(creado.idUsuario);
      return null;
    } catch (e) {
      return e.message;
    }
  };

  const cerrarSesion = () => { abrirSesion(null); };

  return (
    <AuthContext.Provider value={{ usuario, iniciarSesion, registrar, cerrarSesion }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
