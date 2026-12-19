import { useCallback, useEffect, useState } from 'react';
import { api } from '../api/client';
import { useData } from '../context/DataContext';
import { useToast } from '../context/ToastContext';
import { toMillis } from '../data/mappers';
import { formatCurrency, formatDate, fullName } from '../utils/format';
import ConfirmModal from '../components/ConfirmModal';
import DataTable from '../components/DataTable';
import StatusBadge from '../components/StatusBadge';

const OPERATION_LABELS = { INSERT: 'Creación', UPDATE: 'Modificación', DELETE: 'Eliminación' };
const TABLE_LABELS = { users: 'Usuarios', products: 'Productos', auctions: 'Subastas', bids: 'Pujas' };

/** Short text with the fields that changed in an audit record */
function describeChange(entry) {
  const before = entry.oldData || {};
  const after = entry.newData || {};
  if (entry.operation === 'INSERT') return 'Registro nuevo';
  if (entry.operation === 'DELETE') return 'Registro eliminado';
  const changed = Object.keys(after).filter(k => JSON.stringify(before[k]) !== JSON.stringify(after[k]));
  return changed.map(k => `${k}: ${before[k] ?? '—'} → ${after[k] ?? '—'}`).join(' · ') || 'Sin cambios';
}

/** Audit tab: latest changes recorded by the database triggers */
function AuditLog() {
  const [table, setTable] = useState('');
  const [entries, setEntries] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const load = useCallback(() => {
    setLoading(true);
    api.auditLog(table, 100)
      .then(list => { setEntries(list); setError(''); })
      .catch(e => setError(e.message))
      .finally(() => setLoading(false));
  }, [table]);

  useEffect(() => { load(); }, [load]);

  const rows = entries.map(e => ({
    key: e.auditId,
    cells: [formatDate(toMillis(e.changedAt)), TABLE_LABELS[e.tableName] || e.tableName, OPERATION_LABELS[e.operation] || e.operation,
      e.recordId, <small style={{ wordBreak: 'break-word' }}>{describeChange(e)}</small>]
  }));

  return (
    <>
      <div className="filters">
        <select aria-label="Filtrar por tabla" value={table} onChange={e => setTable(e.target.value)}>
          <option value="">Todas las tablas</option>
          {Object.entries(TABLE_LABELS).map(([key, label]) => <option key={key} value={key}>{label}</option>)}
        </select>
        <button className="btn btn--outline btn--small" onClick={load}>Actualizar</button>
      </div>
      {error && <span className="error-message">{error}</span>}
      {loading
        ? <p className="text-muted">Cargando auditoría…</p>
        : <DataTable columns={['Fecha', 'Tabla', 'Operación', 'ID', 'Detalle']} rows={rows} emptyText="No hay cambios registrados." />}
    </>
  );
}

/** Administrator-only panel (RF10, RF11, RF12) */
export default function AdminPanel() {
  const { data, actions } = useData();
  const { showToast } = useToast();
  const [tab, setTab] = useState('users');
  const [pending, setPending] = useState(null); // action waiting for confirmation

  const findProduct = id => data.products.find(p => p.id === id);
  const findUser = id => data.users.find(u => u.id === id);

  const runAction = async () => {
    const { type, id } = pending;
    setPending(null);
    try {
      if (type === 'block') {
        const updated = await actions.toggleBlocked(id);
        showToast(`Usuario ${updated.blocked ? 'bloqueado' : 'desbloqueado'}.`, 'success');
      }
      if (type === 'delete') {
        await actions.deleteProduct(id);
        showToast('Producto eliminado.', 'success');
      }
      if (type === 'close') {
        await actions.closeAuction(id);
        showToast('Subasta cerrada y ganador declarado.', 'success');
      }
    } catch (e) {
      showToast(e.message, 'error');
    }
  };

  const tables = {
    users: {
      columns: ['Usuario', 'Correo', 'Rol', 'Estado', 'Acción'],
      rows: data.users.map(u => ({
        key: u.id,
        cells: [
          fullName(u), u.email,
          <span className={`badge ${u.role === 'admin' ? 'badge--admin' : 'badge--finished'}`}>{u.role === 'admin' ? 'Administrador' : 'Cliente'}</span>,
          <span className={`badge ${u.blocked ? 'badge--blocked' : 'badge--active'}`}>{u.blocked ? 'Bloqueado' : 'Activo'}</span>,
          u.role === 'admin' ? '—' : (
            <button className={`btn ${u.blocked ? 'btn--outline' : 'btn--danger'} btn--small`}
              onClick={() => setPending({ type: 'block', id: u.id, text: `¿${u.blocked ? 'Desbloquear' : 'Bloquear'} a ${fullName(u)}?` })}>
              {u.blocked ? 'Desbloquear' : 'Bloquear'}
            </button>)
        ]
      }))
    },
    products: {
      columns: ['Producto', 'Vendedor', 'Precio inicial', 'Acción'],
      rows: data.products.map(p => ({
        key: p.id,
        cells: [p.name, fullName(findUser(p.sellerId)), formatCurrency(p.startingPrice),
          <button className="btn btn--danger btn--small" onClick={() => setPending({ type: 'delete', id: p.id, text: `¿Eliminar "${p.name}"? Solo se pueden eliminar productos sin una subasta activa.` })}>Eliminar</button>]
      }))
    },
    auctions: {
      columns: ['Producto', 'Estado', 'Puja actual', 'Pujas', 'Acción'],
      rows: data.auctions.filter(a => findProduct(a.productId)).map(a => ({
        key: a.id,
        cells: [findProduct(a.productId).name, <StatusBadge auction={a} />, formatCurrency(a.currentPrice), data.bids.filter(b => b.auctionId === a.id).length,
          a.status === 'active'
            ? <button className="btn btn--danger btn--small" onClick={() => setPending({ type: 'close', id: a.id, text: '¿Cerrar esta subasta ahora? No se puede deshacer.' })}>Cerrar subasta</button>
            : '—']
      }))
    }
  };

  const activeUsers = data.users.filter(u => !u.blocked).length;

  return (
    <>
      <div className="page-header"><h1>Panel de administración</h1><p>Supervisa usuarios, productos, subastas y la auditoría de la plataforma.</p></div>
      <div className="grid grid--4" style={{ marginBottom: '1.5rem' }}>
        <div className="card stat"><div className="stat__icon" style={{ background: 'var(--ink-soft)' }}>👥</div><div><strong>{data.users.length}</strong><span>Usuarios ({activeUsers} activos)</span></div></div>
        <div className="card stat"><div className="stat__icon" style={{ background: 'var(--gold-soft)' }}>📦</div><div><strong>{data.products.length}</strong><span>Productos</span></div></div>
        <div className="card stat"><div className="stat__icon" style={{ background: 'var(--green-soft)' }}>🔨</div><div><strong>{data.auctions.filter(a => a.status === 'active').length}</strong><span>Subastas activas</span></div></div>
        <div className="card stat"><div className="stat__icon" style={{ background: 'var(--red-soft)' }}>💰</div><div><strong>{data.bids.length}</strong><span>Pujas totales</span></div></div>
      </div>
      <div className="card">
        <div className="tabs" role="tablist">
          {[['users', 'Usuarios'], ['products', 'Productos'], ['auctions', 'Subastas'], ['audit', 'Auditoría']].map(([key, label]) => (
            <button key={key} role="tab" className={`tab ${tab === key ? 'active' : ''}`} onClick={() => setTab(key)}>{label}</button>
          ))}
        </div>
        {tab === 'audit'
          ? <AuditLog />
          : <DataTable columns={tables[tab].columns} rows={tables[tab].rows} />}
      </div>
      <ConfirmModal open={!!pending} title="Confirmar acción" message={pending?.text} onConfirm={runAction} onCancel={() => setPending(null)} />
    </>
  );
}
