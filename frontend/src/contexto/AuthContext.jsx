/* =========================================================
   Contexto de autenticación: usuario conectado y su rol
   ========================================================= */
import { createContext, useContext, useState } from 'react';
import { guardarSesion, leerSesion, siguienteId } from '../datos/almacen';
import { useDatos } from './DatosContext';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const { datos, actualizar } = useDatos();
  const [idUsuario, setIdUsuario] = useState(() => leerSesion()?.idUsuario ?? null);

  const usuario = datos.usuarios.find(u => u.id === idUsuario) || null;

  /** Valida correo y contraseña; devuelve { error } o { usuario } si todo salió bien */
  const iniciarSesion = (correo, contrasena) => {
    const encontrado = datos.usuarios.find(u => u.correo.toLowerCase() === correo.trim().toLowerCase());
    if (!encontrado || encontrado.contrasena !== contrasena) return { error: 'Correo o contraseña incorrectos.' };
    if (encontrado.bloqueado) return { error: 'Tu cuenta está bloqueada por el administrador.' };
    setIdUsuario(encontrado.id);
    guardarSesion(encontrado.id);
    return { usuario: encontrado };
  };

  /** Registra un cliente nuevo (RF01) validando que el correo no exista (RF03) */
  const registrar = nuevo => {
    if (datos.usuarios.some(u => u.correo.toLowerCase() === nuevo.correo.toLowerCase())) {
      return 'Ya existe una cuenta con ese correo.';
    }
    const id = siguienteId(datos.usuarios);
    actualizar(d => ({ ...d, usuarios: [...d.usuarios, { ...nuevo, id, rol: 'cliente', bloqueado: false }] }));
    setIdUsuario(id);
    guardarSesion(id);
    return null;
  };

  const cerrarSesion = () => {
    setIdUsuario(null);
    guardarSesion(null);
  };

  return (
    <AuthContext.Provider value={{ usuario, iniciarSesion, registrar, cerrarSesion }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
