/* =========================================================
   Almacenamiento local (localStorage) de datos y sesión
   ========================================================= */
import { crearDatosIniciales } from './datosIniciales';

const CLAVE_DATOS = 'playnow_react_datos_v1';
const CLAVE_SESION = 'playnow_react_sesion_v1';

export function cargarDatos() {
  try {
    const guardado = localStorage.getItem(CLAVE_DATOS);
    if (guardado) return JSON.parse(guardado);
  } catch (e) { /* almacenamiento no disponible */ }
  return crearDatosIniciales();
}

export function guardarDatos(datos) {
  try { localStorage.setItem(CLAVE_DATOS, JSON.stringify(datos)); } catch (e) { /* sin almacenamiento */ }
}

export function leerSesion() {
  try { return JSON.parse(localStorage.getItem(CLAVE_SESION)); } catch (e) { return null; }
}

export function guardarSesion(idUsuario) {
  try {
    if (idUsuario) localStorage.setItem(CLAVE_SESION, JSON.stringify({ idUsuario }));
    else localStorage.removeItem(CLAVE_SESION);
  } catch (e) { /* nada */ }
}

export function borrarTodo() {
  try { localStorage.removeItem(CLAVE_DATOS); localStorage.removeItem(CLAVE_SESION); } catch (e) { /* nada */ }
}

export const siguienteId = lista => lista.reduce((max, el) => Math.max(max, el.id || 0), 0) + 1;
