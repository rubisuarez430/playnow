import { COLORES_CATEGORIA, ICONOS_CATEGORIA } from '../datos/datosIniciales';

/** Ilustración del producto según su categoría */
export default function ImagenProducto({ categoria, clase = 'subasta-card__imagen', estilo = {} }) {
  const color = COLORES_CATEGORIA[categoria] || COLORES_CATEGORIA.hogar;
  return (
    <div
      className={clase}
      style={{ background: color.fondo, color: color.trazo, ...estilo }}
      dangerouslySetInnerHTML={{ __html: ICONOS_CATEGORIA[categoria] || ICONOS_CATEGORIA.hogar }}
    />
  );
}
