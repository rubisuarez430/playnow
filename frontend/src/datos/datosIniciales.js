/* =========================================================
   PlayNow - Datos de demostración
   Mientras se conecta la API del back-end, la aplicación
   trabaja con estos datos guardados en el navegador.
   ========================================================= */

export const HORA = 60 * 60 * 1000;
export const DIA = 24 * HORA;

/* Iconos SVG por categoría de producto */
export const ICONOS_CATEGORIA = {
  deportes: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><circle cx="16" cy="44" r="10"/><circle cx="48" cy="44" r="10"/><path d="M16 44l10-18h14l8 18M26 26l-4-8h-6M40 26l-6 18"/></svg>',
  tecnologia: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="20" width="48" height="26" rx="13"/><path d="M20 29v8M16 33h8"/><circle cx="42" cy="30" r="2"/><circle cx="48" cy="36" r="2"/></svg>',
  coleccion: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><circle cx="32" cy="36" r="18"/><path d="M32 26v10l7 5M28 12h8M32 12v6"/></svg>',
  hogar: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M10 30L32 12l22 18"/><path d="M16 26v26h32V26"/><rect x="27" y="36" width="10" height="16"/></svg>',
  moda: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10l-12 8 6 10 6-3v29h20V25l6 3 6-10-12-8c-2 4-6 6-10 6s-8-2-10-6z"/></svg>',
  arte: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><rect x="10" y="12" width="44" height="40" rx="3"/><path d="M10 42l14-12 10 9 8-6 12 9"/><circle cx="42" cy="24" r="4"/></svg>'
};

export const COLORES_CATEGORIA = {
  deportes:   { fondo: '#E1F2E8', trazo: '#2E7D4F' },
  tecnologia: { fondo: '#E6E9F2', trazo: '#2A3560' },
  coleccion:  { fondo: '#F6EDCF', trazo: '#9C7C14' },
  hogar:      { fondo: '#FBE9DD', trazo: '#B5652B' },
  moda:       { fondo: '#F3E3F0', trazo: '#8A3C7A' },
  arte:       { fondo: '#FBE4E1', trazo: '#C8372D' }
};

export const NOMBRES_CATEGORIA = {
  deportes: 'Deportes', tecnologia: 'Tecnología', coleccion: 'Colección',
  hogar: 'Hogar', moda: 'Moda', arte: 'Arte'
};

export function crearDatosIniciales() {
  const ahora = Date.now();
  return {
    usuarios: [
      { id: 1, nombres: 'Laura', apellidos: 'Mendoza', correo: 'laura.mendoza@correo.com', contrasena: '123456', fechaNacimiento: '1998-04-12', rol: 'admin', bloqueado: false },
      { id: 2, nombres: 'Andrés', apellidos: 'Rojas', correo: 'andres.rojas@correo.com', contrasena: '123456', fechaNacimiento: '2000-09-03', rol: 'cliente', bloqueado: false },
      { id: 3, nombres: 'Camila', apellidos: 'Vargas', correo: 'camila.vargas@correo.com', contrasena: '123456', fechaNacimiento: '2002-01-25', rol: 'cliente', bloqueado: false },
      { id: 4, nombres: 'Diego', apellidos: 'Castro', correo: 'diego.castro@correo.com', contrasena: '123456', fechaNacimiento: '1995-11-30', rol: 'cliente', bloqueado: false },
      { id: 5, nombres: 'Valentina', apellidos: 'Ortiz', correo: 'valentina.ortiz@correo.com', contrasena: '123456', fechaNacimiento: '1999-06-18', rol: 'cliente', bloqueado: true }
    ],
    productos: [
      { id: 1, nombre: 'Bicicleta de montaña', descripcion: 'Rin 29, marco de aluminio, cambios Shimano de 21 velocidades. Poco uso, siempre guardada bajo techo.', precioInicial: 850000, categoria: 'deportes', idVendedor: 2 },
      { id: 2, nombre: 'Consola de videojuegos', descripcion: 'Incluye dos controles inalámbricos y tres juegos físicos. Funciona perfectamente.', precioInicial: 1200000, categoria: 'tecnologia', idVendedor: 3 },
      { id: 3, nombre: 'Reloj de bolsillo antiguo', descripcion: 'Reloj de colección de los años 50, mecanismo de cuerda revisado y funcionando.', precioInicial: 300000, categoria: 'coleccion', idVendedor: 2 },
      { id: 4, nombre: 'Lámpara de pie nórdica', descripcion: 'Base de madera natural y pantalla de lino. Ideal para sala o estudio.', precioInicial: 180000, categoria: 'hogar', idVendedor: 4 },
      { id: 5, nombre: 'Chaqueta de cuero', descripcion: 'Talla M, cuero genuino color café, forro interior acolchado.', precioInicial: 250000, categoria: 'moda', idVendedor: 3 },
      { id: 6, nombre: 'Cuadro al óleo', descripcion: 'Paisaje de los Andes pintado a mano, 60 x 80 cm, con marco de madera.', precioInicial: 420000, categoria: 'arte', idVendedor: 4 },
      { id: 7, nombre: 'Audífonos inalámbricos', descripcion: 'Cancelación de ruido, 30 horas de batería, con estuche de carga.', precioInicial: 320000, categoria: 'tecnologia', idVendedor: 2 }
    ],
    subastas: [
      { id: 1, idProducto: 1, inicio: ahora - DIA, fin: ahora + 2 * DIA + 5 * HORA, incrementoMinimo: 20000, precioActual: 890000, estado: 'activa', idGanador: null },
      { id: 2, idProducto: 2, inicio: ahora - 8 * DIA, fin: ahora - 2 * DIA, incrementoMinimo: 50000, precioActual: 1300000, estado: 'finalizada', idGanador: 4 },
      { id: 3, idProducto: 3, inicio: ahora - 2 * HORA, fin: ahora + 4 * DIA, incrementoMinimo: 10000, precioActual: 300000, estado: 'activa', idGanador: null },
      { id: 4, idProducto: 4, inicio: ahora - DIA, fin: ahora + 50 * 60 * 1000, incrementoMinimo: 10000, precioActual: 210000, estado: 'activa', idGanador: null },
      { id: 5, idProducto: 5, inicio: ahora - 3 * HORA, fin: ahora + DIA + 3 * HORA, incrementoMinimo: 15000, precioActual: 265000, estado: 'activa', idGanador: null },
      { id: 6, idProducto: 6, inicio: ahora - 5 * HORA, fin: ahora + 6 * DIA, incrementoMinimo: 25000, precioActual: 420000, estado: 'activa', idGanador: null }
    ],
    pujas: [
      { id: 1, idSubasta: 1, idUsuario: 3, monto: 870000, fecha: ahora - 20 * HORA },
      { id: 2, idSubasta: 1, idUsuario: 4, monto: 890000, fecha: ahora - 3 * HORA },
      { id: 3, idSubasta: 2, idUsuario: 2, monto: 1250000, fecha: ahora - 5 * DIA },
      { id: 4, idSubasta: 2, idUsuario: 4, monto: 1300000, fecha: ahora - 3 * DIA },
      { id: 5, idSubasta: 4, idUsuario: 2, monto: 200000, fecha: ahora - 10 * HORA },
      { id: 6, idSubasta: 4, idUsuario: 3, monto: 210000, fecha: ahora - 2 * HORA },
      { id: 7, idSubasta: 5, idUsuario: 4, monto: 265000, fecha: ahora - HORA }
    ],
    notificaciones: [
      { id: 1, idUsuario: 2, tipo: 'Puja superada', mensaje: 'Tu puja en "Lámpara de pie nórdica" fue superada.', fecha: ahora - 2 * HORA, leida: false },
      { id: 2, idUsuario: 2, tipo: 'Subasta finalizada', mensaje: 'La subasta de "Consola de videojuegos" finalizó. No fuiste el ganador.', fecha: ahora - 2 * DIA, leida: true },
      { id: 3, idUsuario: 2, tipo: 'Nueva puja', mensaje: 'Recibiste una nueva puja en tu "Bicicleta de montaña".', fecha: ahora - 3 * HORA, leida: false },
      { id: 4, idUsuario: 4, tipo: 'Subasta ganada', mensaje: '¡Ganaste la subasta de "Consola de videojuegos"!', fecha: ahora - 2 * DIA, leida: true }
    ],
    sugerencias: [
      { idUsuario: 2, idProducto: 6, motivo: 'Te gustan los artículos de colección y arte.' },
      { idUsuario: 2, idProducto: 5, motivo: 'Popular entre usuarios con tus intereses.' }
    ]
  };
}

