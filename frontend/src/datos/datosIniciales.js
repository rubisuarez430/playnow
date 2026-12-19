/* =========================================================
   PlayNow - Catálogo de categorías (iconos, colores y nombres)
   Los usuarios, productos, subastas y pujas vienen de la API.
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
  otros: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22l20-10 20 10v22L32 54 12 44z"/><path d="M12 22l20 10 20-10M32 32v22"/></svg>',
  arte: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><rect x="10" y="12" width="44" height="40" rx="3"/><path d="M10 42l14-12 10 9 8-6 12 9"/><circle cx="42" cy="24" r="4"/></svg>'
};

export const COLORES_CATEGORIA = {
  deportes:   { fondo: '#E1F2E8', trazo: '#2E7D4F' },
  tecnologia: { fondo: '#E6E9F2', trazo: '#2A3560' },
  coleccion:  { fondo: '#F6EDCF', trazo: '#9C7C14' },
  hogar:      { fondo: '#FBE9DD', trazo: '#B5652B' },
  moda:       { fondo: '#F3E3F0', trazo: '#8A3C7A' },
  arte:       { fondo: '#FBE4E1', trazo: '#C8372D' },
  otros:      { fondo: '#ECEEF2', trazo: '#4B5266' }
};

export const NOMBRES_CATEGORIA = {
  deportes: 'Deportes', tecnologia: 'Tecnología', coleccion: 'Colección',
  hogar: 'Hogar', moda: 'Moda', arte: 'Arte', otros: 'Otros'
};
