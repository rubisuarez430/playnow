/**
 * Generic table: receives the column titles and the rows.
 * Used in the history page and in the admin panel.
 */
export default function DataTable({ columns, rows, emptyText = 'No hay datos para mostrar.' }) {
  if (rows.length === 0) return <div className="empty"><p>{emptyText}</p></div>;
  return (
    <div className="table-wrapper">
      <table>
        <thead><tr>{columns.map(c => <th key={c}>{c}</th>)}</tr></thead>
        <tbody>
          {rows.map(row => (
            <tr key={row.key}>{row.cells.map((cell, i) => <td key={i}>{cell}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
