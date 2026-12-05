/** Ventana para confirmar acciones importantes antes de ejecutarlas */
export default function ModalConfirmacion({ abierto, titulo, mensaje, textoConfirmar = 'Confirmar', onConfirmar, onCancelar }) {
  if (!abierto) return null;
  return (
    <div className="modal-fondo" role="dialog" aria-modal="true" onClick={onCancelar}>
      <div className="tarjeta modal" onClick={e => e.stopPropagation()}>
        <h3>{titulo}</h3>
        <p className="mt-1">{mensaje}</p>
        <div className="modal__acciones">
          <button className="btn btn--borde btn--pequeno" onClick={onCancelar}>Cancelar</button>
          <button className="btn btn--peligro btn--pequeno" onClick={onConfirmar}>{textoConfirmar}</button>
        </div>
      </div>
    </div>
  );
}
