import { useState } from 'react';

/**
 * Generic table: receives the column titles and the rows.
 * Long lists are split in pages of pageSize rows.
 * Used in the history page and in the admin panel.
 */
export default function DataTable({ columns, rows, emptyText = 'No hay datos para mostrar.', pageSize = 10 }) {
  const [page, setPage] = useState(0);
  if (rows.length === 0) return <div className="empty"><p>{emptyText}</p></div>;

  const pages = Math.ceil(rows.length / pageSize);
  const current = Math.min(page, pages - 1);
  const visible = rows.slice(current * pageSize, (current + 1) * pageSize);

  return (
    <>
      <div className="table-wrapper">
        <table>
          <thead><tr>{columns.map(c => <th key={c}>{c}</th>)}</tr></thead>
          <tbody>
            {visible.map(row => (
              <tr key={row.key}>{row.cells.map((cell, i) => <td key={i}>{cell}</td>)}</tr>
            ))}
          </tbody>
        </table>
      </div>
      {pages > 1 && (
        <nav className="pagination" aria-label="Paginación de la tabla">
          <button className="btn btn--outline btn--small" disabled={current === 0} onClick={() => setPage(current - 1)}>Anterior</button>
          <span>Página {current + 1} de {pages} · {rows.length} registros</span>
          <button className="btn btn--outline btn--small" disabled={current === pages - 1} onClick={() => setPage(current + 1)}>Siguiente</button>
        </nav>
      )}
    </>
  );
}
