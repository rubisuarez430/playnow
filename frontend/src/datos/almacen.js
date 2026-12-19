/* =========================================================
   Sesión del usuario guardada en el navegador (localStorage).
   Los datos de la plataforma vienen de la API REST.
   ========================================================= */
const CLAVE_SESION = 'playnow_sesion_v2';

export function leerSesion() {
  try { return JSON.parse(localStorage.getItem(CLAVE_SESION)); } catch (e) { return null; }
}

export function guardarSesion(idUsuario) {
  try {
    if (idUsuario) localStorage.setItem(CLAVE_SESION, JSON.stringify({ idUsuario }));
    else localStorage.removeItem(CLAVE_SESION);
  } catch (e) { /* almacenamiento no disponible */ }
}
