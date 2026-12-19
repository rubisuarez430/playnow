/* =========================================================
   Convierte las respuestas JSON de la API al formato que
   usan los componentes (ids simples y fechas en milisegundos)
   ========================================================= */

/** "2026-12-18T20:00:00.123456" -> milisegundos (hora local) */
export const aMilisegundos = texto => (texto ? new Date(texto.slice(0, 23)).getTime() : null);

export const mapearUsuario = u => ({
  id: u.idUsuario, nombres: u.nombres, apellidos: u.apellidos, correo: u.correo,
  fechaNacimiento: u.fechaNacimiento, rol: u.rol, bloqueado: u.bloqueado
});

export const mapearProducto = p => ({
  id: p.idProducto, nombre: p.nombre, descripcion: p.descripcion, precioInicial: Number(p.precioInicial),
  categoria: p.categoria || 'otros', imagenUrl: p.imagenUrl, idVendedor: p.vendedor?.idUsuario
});

export const mapearSubasta = s => ({
  id: s.idSubasta, idProducto: s.producto?.idProducto, inicio: aMilisegundos(s.fechaInicio), fin: aMilisegundos(s.fechaFin),
  incrementoMinimo: Number(s.incrementoMinimo), precioActual: Number(s.precioActual), estado: s.estado,
  idGanador: s.ganador ? s.ganador.idUsuario : null
});

export const mapearPuja = p => ({
  id: p.idPuja, idSubasta: p.idSubasta, idUsuario: p.usuario?.idUsuario, monto: Number(p.monto), fecha: aMilisegundos(p.fechaHora)
});

export const mapearNotificacion = n => ({
  id: n.idNotificacion, idUsuario: n.idUsuario, tipo: n.tipo, mensaje: n.mensaje, fecha: aMilisegundos(n.fechaHora), leida: n.leida
});

export const mapearSugerencia = s => ({ idUsuario: s.idUsuario, idProducto: s.idProducto, motivo: s.motivo });

/** Fecha local en el formato que espera la API (yyyy-MM-ddTHH:mm:ss) */
export const aFechaApi = valorDatetimeLocal => (valorDatetimeLocal.length === 16 ? `${valorDatetimeLocal}:00` : valorDatetimeLocal);
