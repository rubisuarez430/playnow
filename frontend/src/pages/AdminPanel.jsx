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
const SOURCE_LABELS = { api: 'API', scheduler: 'Cierre automático', seed: 'Datos de ejemplo' };
const AUDIT_PAGE_SIZE = 50;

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
function AuditLog({ users }) {
  const [table, setTable] = useState('');
  const [entries, setEntries] = useState([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(0);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  /** Loads one page from the server; page 0 replaces the list, the next ones are added at the end */
  const load = useCallback(pageNumber => {
    setLoading(true);
    api.auditLog(table, pageNumber, AUDIT_PAGE_SIZE)
      .then(result => {
        setEntries(previous => (pageNumber === 0 ? result.items : [...previous, ...result.items]));
        setTotal(result.total);
        setPage(pageNumber);
        setError('');
      })
      .catch(e => setError(e.message))
      .finally(() => setLoading(false));
  }, [table]);

  useEffect(() => { load(0); }, [load]);

  /** Who made the change: the logged-in user that called the API, or the automatic process */
  const author = entry => {
    if (entry.appUserId) {
      const found = users.find(u => u.id === entry.appUserId);
      return found ? fullName(found) : `Usuario ${entry.appUserId}`;
    }
    return SOURCE_LABELS[entry.source] || entry.source || '—';
  };

  const rows = entries.map(e => ({
    key: e.auditId,
    cells: [formatDate(toMillis(e.changedAt)), TABLE_LABELS[e.tableName] || e.tableName, OPERATION_LABELS[e.operation] || e.operation,
      e.recordId, author(e), <small style={{ wordBreak: 'break-word' }}>{describeChange(e)}</small>]
  }));

  return (
    <>
      <div className="filters">
        <select aria-label="Filtrar por tabla" value={table} onChange={e => setTable(e.target.value)}>
          <option value="">Todas las tablas</option>
          {Object.entries(TABLE_LABELS).map(([key, label]) => <option key={key} value={key}>{label}</option>)}
        </select>
        <button className="btn btn--outline btn--small" onClick={() => load(0)}>Actualizar</button>
        <span className="text-muted" style={{ fontSize: '.85rem' }}>{entries.length} de {total} cambios</span>
      </div>
      {error && <span className="error-message">{error}</span>}
      {loading && entries.length === 0
        ? <p className="text-muted">Cargando auditoría…</p>
        : <DataTable columns={['Fecha', 'Tabla', 'Operación', 'ID', 'Usuario', 'Detalle']} rows={rows}
            emptyText="No hay cambios registrados." pageSize={rows.length || 1} />}
      {entries.length < total && (
        <div className="load-more">
          <button className="btn btn--outline" disabled={loading} onClick={() => load(page + 1)}>
            {loading ? 'Cargando…' : 'Cargar más'}
          </button>
        </div>
      )}
    </>
  );
}

/** Administrator-only panel (RF10, RF11, RF12) */
export default function AdminPanel() {
  const { data, actions } = useData();
  const { showToast } = useToast();
  const [tab, setTab] = useState('users');
  const [pending, setPending] = useState(null); // action waiting for confirmation
  const [summary, setSummary] = useState([]);

  // Auction report from the database view v_auction_summary (bids, highest bid and winner per auction)
  useEffect(() => {
    api.auctionSummary().then(setSummary).catch(e => showToast(e.message, 'error'));
  }, [data.auctions, data.bids, showToast]);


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
        cells: [p.name, fullName(p.seller), formatCurrency(p.startingPrice),
          <button className="btn btn--danger btn--small" onClick={() => setPending({ type: 'delete', id: p.id, text: `¿Eliminar "${p.name}"? Solo se pueden eliminar productos sin una subasta activa.` })}>Eliminar</button>]
      }))
    },
    auctions: {
      columns: ['Producto', 'Vendedor', 'Estado', 'Puja actual', 'Pujas', 'Ganador', 'Acción'],
      rows: summary.map(s => {
        const auction = data.auctions.find(a => a.id === s.auctionId);
        return {
          key: s.auctionId,
          cells: [
            s.productDeleted ? <span>{s.productName} <small className="text-muted">(eliminado)</small></span> : s.productName,
            s.sellerName,
            auction ? <StatusBadge auction={auction} /> : s.status,
            formatCurrency(Number(s.currentPrice)), s.bidCount, s.winnerName || '—',
            s.status === 'active'
              ? <button className="btn btn--danger btn--small" onClick={() => setPending({ type: 'close', id: s.auctionId, text: '¿Cerrar esta subasta ahora? No se puede deshacer.' })}>Cerrar subasta</button>
              : '—']
        };
      })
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
          ? <AuditLog users={data.users} />
          : <DataTable columns={tables[tab].columns} rows={tables[tab].rows} />}
      </div>
      <ConfirmModal open={!!pending} title="Confirmar acción" message={pending?.text} onConfirm={runAction} onCancel={() => setPending(null)} />
    </>
  );
}
