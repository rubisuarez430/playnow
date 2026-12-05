import { moneda, fechaCorta } from '../utilidades/formato';

/** Historial de pujas de una subasta, de la más alta a la más baja */
export default function TablaPujas({ pujas, usuarios }) {
  if (pujas.length === 0) return <p className="texto-suave">Aún no hay pujas. ¡Sé el primero!</p>;
  return (
    <div className="tabla-contenedor mt-1">
      <table>
        <thead><tr><th>Usuario</th><th>Monto</th><th>Fecha</th></tr></thead>
        <tbody>
          {pujas.map((p, i) => (
            <tr key={p.id}>
              <td>{i === 0 ? '🏆 ' : ''}{usuarios.find(u => u.id === p.idUsuario)?.nombres}</td>
              <td><strong>{moneda(p.monto)}</strong></td>
              <td>{fechaCorta(p.fecha)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
