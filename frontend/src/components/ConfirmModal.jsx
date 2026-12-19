/** Dialog to confirm important actions before running them */
export default function ConfirmModal({ open, title, message, confirmText = 'Confirmar', onConfirm, onCancel }) {
  if (!open) return null;
  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true" onClick={onCancel}>
      <div className="card modal" onClick={e => e.stopPropagation()}>
        <h3>{title}</h3>
        <p className="mt-1">{message}</p>
        <div className="modal__actions">
          <button className="btn btn--outline btn--small" onClick={onCancel}>Cancelar</button>
          <button className="btn btn--danger btn--small" onClick={onConfirm}>{confirmText}</button>
        </div>
      </div>
    </div>
  );
}
