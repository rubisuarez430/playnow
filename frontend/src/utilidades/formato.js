/* =========================================================
   Funciones de formato: moneda, fechas y tiempo restante
   ========================================================= */
import { HORA, DIA } from '../datos/datosIniciales';

const formatoMoneda = new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 });

export const moneda = valor => formatoMoneda.format(valor);

export const fechaCorta = ms =>
  new Date(ms).toLocaleString('es-CO', { day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit' });

export const nombreCompleto = usuario => (usuario ? `${usuario.nombres} ${usuario.apellidos}` : '—');

/** Calcula días, horas, minutos y segundos que faltan para una fecha */
export function calcularTiempoRestante(fin) {
  const ms = Math.max(0, fin - Date.now());
  return {
    total: ms,
    dias: Math.floor(ms / DIA),
    horas: Math.floor((ms % DIA) / HORA),
    minutos: Math.floor((ms % HORA) / 60000),
    segundos: Math.floor((ms % 60000) / 1000)
  };
}

/** Texto corto del tiempo restante, por ejemplo "2d 5h 30m" o "00:45:12" */
export function textoTiempo(t) {
  if (t.total === 0) return 'Finalizada';
  if (t.dias > 0) return `${t.dias}d ${t.horas}h ${t.minutos}m`;
  const dos = n => String(n).padStart(2, '0');
  return `${dos(t.horas)}:${dos(t.minutos)}:${dos(t.segundos)}`;
}

export const esUrgente = fin => fin - Date.now() > 0 && fin - Date.now() < 2 * HORA;
