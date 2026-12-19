import { useToast } from '../context/ToastContext';

/** Temporary messages in the bottom corner (RNF02) */
export default function Toasts() {
  const { toasts } = useToast();
  return (
    <div className="toasts" aria-live="polite">
      {toasts.map(t => <div key={t.id} className={`toast toast--${t.type}`}>{t.message}</div>)}
    </div>
  );
}
