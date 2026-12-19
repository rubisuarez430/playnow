/* =========================================================
   Cliente HTTP: todas las peticiones a la API REST de PlayNow
   ========================================================= */

/**
 * Dirección de la API (variable VITE_API_URL).
 * - En desarrollo: http://localhost:8082 (archivo .env.development).
 * - En producción: "/" porque la app se sirve desde el mismo servidor de la API (archivo .env.production).
 */
const direccion = import.meta.env.VITE_API_URL || 'http://localhost:8082';
export const URL_API = direccion === '/' ? '' : direccion.replace(/\/$/, '');

/** Error de la API con el código HTTP y los campos que fallaron la validación */
export class ErrorApi extends Error {
  constructor(mensaje, estado, campos) {
    super(mensaje);
    this.estado = estado;
    this.campos = campos || null;
  }
}

/** Envía una petición JSON y devuelve la respuesta ya convertida, o lanza un ErrorApi */
async function peticion(metodo, ruta, cuerpo) {
  let respuesta;
  try {
    respuesta = await fetch(URL_API + ruta, {
      method: metodo,
      headers: cuerpo !== undefined ? { 'Content-Type': 'application/json' } : undefined,
      body: cuerpo !== undefined ? JSON.stringify(cuerpo) : undefined
    });
  } catch (e) {
    throw new ErrorApi('No se pudo conectar con el servidor. Revisa tu conexión e inténtalo de nuevo.', 0);
  }
  if (respuesta.status === 204) return null;
  const datos = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    const campos = datos?.campos;
    const detalle = campos ? Object.values(campos).join(' ') : '';
    const mensaje = detalle && !detalle.includes(datos?.mensaje) ? detalle : (datos?.mensaje || 'Ocurrió un error inesperado.');
    throw new ErrorApi(mensaje, respuesta.status, campos);
  }
  return datos;
}

export const api = {
  // Autenticación
  login: (correo, contrasena) => peticion('POST', '/api/auth/login', { correo, contrasena }),
  registrar: datos => peticion('POST', '/api/auth/registro', datos),

  // Usuarios
  usuarios: () => peticion('GET', '/api/usuarios'),
  actualizarUsuario: (id, datos) => peticion('PUT', `/api/usuarios/${id}`, datos),
  cambiarBloqueo: id => peticion('PATCH', `/api/usuarios/${id}/bloqueo`),
  notificaciones: idUsuario => peticion('GET', `/api/usuarios/${idUsuario}/notificaciones`),
  marcarNotificacionLeida: id => peticion('PATCH', `/api/notificaciones/${id}/leida`),
  marcarTodasLeidas: idUsuario => peticion('PATCH', `/api/usuarios/${idUsuario}/notificaciones/leidas`),
  sugerencias: idUsuario => peticion('GET', `/api/usuarios/${idUsuario}/sugerencias`),

  // Productos
  productos: () => peticion('GET', '/api/productos'),
  publicarProducto: datos => peticion('POST', '/api/productos', datos),
  eliminarProducto: id => peticion('DELETE', `/api/productos/${id}`),

  // Subastas y pujas
  subastas: () => peticion('GET', '/api/subastas?estado=todas'),
  crearSubasta: datos => peticion('POST', '/api/subastas', datos),
  cerrarSubasta: id => peticion('POST', `/api/subastas/${id}/cerrar`),
  pujas: () => peticion('GET', '/api/pujas'),
  pujar: (idSubasta, idUsuario, monto) => peticion('POST', `/api/subastas/${idSubasta}/pujas`, { idUsuario, monto })
};
