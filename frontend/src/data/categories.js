/* =========================================================
   Product categories: icons, colors and display names
   ========================================================= */

/** SVG icon of each category (shown instead of a photo) */
export const CATEGORY_ICONS = {
  sports: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><circle cx="16" cy="44" r="10"/><circle cx="48" cy="44" r="10"/><path d="M16 44l10-18h14l8 18M26 26l-4-8h-6M40 26l-6 18"/></svg>',
  technology: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><rect x="8" y="20" width="48" height="26" rx="13"/><path d="M20 29v8M16 33h8"/><circle cx="42" cy="30" r="2"/><circle cx="48" cy="36" r="2"/></svg>',
  collectibles: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><circle cx="32" cy="36" r="18"/><path d="M32 26v10l7 5M28 12h8M32 12v6"/></svg>',
  home: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M10 30L32 12l22 18"/><path d="M16 26v26h32V26"/><rect x="27" y="36" width="10" height="16"/></svg>',
  fashion: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10l-12 8 6 10 6-3v29h20V25l6 3 6-10-12-8c-2 4-6 6-10 6s-8-2-10-6z"/></svg>',
  art: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><rect x="10" y="12" width="44" height="40" rx="3"/><path d="M10 42l14-12 10 9 8-6 12 9"/><circle cx="42" cy="24" r="4"/></svg>',
  other: '<svg viewBox="0 0 64 64" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22l20-10 20 10v22L32 54 12 44z"/><path d="M12 22l20 10 20-10M32 32v22"/></svg>'
};

/** Background and stroke color of each category */
export const CATEGORY_COLORS = {
  sports: { background: '#E1F2E8', stroke: '#2E7D4F' },
  technology: { background: '#E6E9F2', stroke: '#2A3560' },
  collectibles: { background: '#F6EDCF', stroke: '#9C7C14' },
  home: { background: '#FBE9DD', stroke: '#B5652B' },
  fashion: { background: '#F3E3F0', stroke: '#8A3C7A' },
  art: { background: '#FBE4E1', stroke: '#C8372D' },
  other: { background: '#ECEEF2', stroke: '#4B5266' }
};

/** Name shown to the user (Spanish UI) */
export const CATEGORY_NAMES = {
  sports: 'Deportes',
  technology: 'Tecnología',
  collectibles: 'Colección',
  home: 'Hogar',
  fashion: 'Moda',
  art: 'Arte',
  other: 'Otros'
};
