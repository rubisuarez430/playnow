/**
 * Tabla genérica: recibe los títulos de las columnas y las filas.
 * Se usa en el historial y en el panel de administración.
 */
export default function TablaDatos({ columnas, filas, vacio = 'No hay datos para mostrar.' }) {
  if (filas.length === 0) return <div className="vacio"><p>{vacio}</p></div>;
  return (
    <div className="tabla-contenedor">
      <table>
        <thead><tr>{columnas.map(c => <th key={c}>{c}</th>)}</tr></thead>
        <tbody>
          {filas.map(fila => (
            <tr key={fila.clave}>{fila.celdas.map((celda, i) => <td key={i}>{celda}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
