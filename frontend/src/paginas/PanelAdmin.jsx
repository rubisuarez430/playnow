import { useState } from 'react';
import { useDatos } from '../contexto/DatosContext';
import { useAvisos } from '../contexto/AvisosContext';
import { moneda, nombreCompleto } from '../utilidades/formato';
import Insignia from '../componentes/Insignia';
import ModalConfirmacion from '../componentes/ModalConfirmacion';
import TablaDatos from '../componentes/TablaDatos';

/** Panel exclusivo del administrador (RF10, RF11, RF12) */
export default function PanelAdmin() {
  const { datos, actualizar } = useDatos();
  const { aviso } = useAvisos();
  const [pestana, setPestana] = useState('usuarios');
  const [accion, setAccion] = useState(null); // acción pendiente de confirmar

  const producto = id => datos.productos.find(p => p.id === id);
  const usuario = id => datos.usuarios.find(u => u.id === id);

  const ejecutarAccion = () => {
    const { tipo, id } = accion;
    if (tipo === 'bloquear') {
      const u = usuario(id);
      actualizar(d => ({ ...d, usuarios: d.usuarios.map(x => (x.id === id ? { ...x, bloqueado: !x.bloqueado } : x)) }));
      aviso(`Usuario ${u.bloqueado ? 'desbloqueado' : 'bloqueado'}.`, 'exito');
    }
    if (tipo === 'eliminar') {
      const idsSubastas = datos.subastas.filter(s => s.idProducto === id).map(s => s.id);
      actualizar(d => ({
        ...d,
        productos: d.productos.filter(p => p.id !== id),
        subastas: d.subastas.filter(s => s.idProducto !== id),
        pujas: d.pujas.filter(p => !idsSubastas.includes(p.idSubasta))
      }));
      aviso('Producto eliminado.', 'exito');
    }
    if (tipo === 'cerrar') {
      actualizar(d => ({ ...d, subastas: d.subastas.map(s => (s.id === id ? { ...s, fin: Date.now() - 1 } : s)) }));
      aviso('Subasta cerrada y ganador declarado.', 'exito');
    }
    setAccion(null);
  };

  const tablas = {
    usuarios: {
      columnas: ['Usuario', 'Correo', 'Rol', 'Estado', 'Acción'],
      filas: datos.usuarios.map(u => ({
        clave: u.id,
        celdas: [
          nombreCompleto(u), u.correo,
          <span className={`insignia ${u.rol === 'admin' ? 'insignia--admin' : 'insignia--finalizada'}`}>{u.rol}</span>,
          <span className={`insignia ${u.bloqueado ? 'insignia--bloqueado' : 'insignia--activa'}`}>{u.bloqueado ? 'Bloqueado' : 'Activo'}</span>,
          u.rol === 'admin' ? '—' : (
            <button className={`btn ${u.bloqueado ? 'btn--borde' : 'btn--peligro'} btn--pequeno`}
              onClick={() => setAccion({ tipo: 'bloquear', id: u.id, texto: `¿${u.bloqueado ? 'Desbloquear' : 'Bloquear'} a ${nombreCompleto(u)}?` })}>
              {u.bloqueado ? 'Desbloquear' : 'Bloquear'}
            </button>)
        ]
      }))
    },
    productos: {
      columnas: ['Producto', 'Vendedor', 'Precio inicial', 'Acción'],
      filas: datos.productos.map(p => ({
        clave: p.id,
        celdas: [p.nombre, nombreCompleto(usuario(p.idVendedor)), moneda(p.precioInicial),
          <button className="btn btn--peligro btn--pequeno" onClick={() => setAccion({ tipo: 'eliminar', id: p.id, texto: `¿Eliminar "${p.nombre}"? También se eliminarán sus subastas.` })}>Eliminar</button>]
      }))
    },
    subastas: {
      columnas: ['Producto', 'Estado', 'Puja actual', 'Pujas', 'Acción'],
      filas: datos.subastas.filter(s => producto(s.idProducto)).map(s => ({
        clave: s.id,
        celdas: [producto(s.idProducto).nombre, <Insignia subasta={s} />, moneda(s.precioActual), datos.pujas.filter(p => p.idSubasta === s.id).length,
          s.estado === 'activa'
            ? <button className="btn btn--peligro btn--pequeno" onClick={() => setAccion({ tipo: 'cerrar', id: s.id, texto: '¿Cerrar esta subasta ahora? No se puede deshacer.' })}>Cerrar subasta</button>
            : '—']
      }))
    }
  };

  const activos = datos.usuarios.filter(u => !u.bloqueado).length;

  return (
    <>
      <div className="encabezado-pagina"><h1>Panel de administración</h1><p>Supervisa usuarios, productos y subastas de la plataforma.</p></div>
      <div className="rejilla rejilla--4" style={{ marginBottom: '1.5rem' }}>
        <div className="tarjeta estadistica"><div className="estadistica__icono" style={{ background: 'var(--tinta-suave)' }}>👥</div><div><strong>{datos.usuarios.length}</strong><span>Usuarios ({activos} activos)</span></div></div>
        <div className="tarjeta estadistica"><div className="estadistica__icono" style={{ background: 'var(--dorado-suave)' }}>📦</div><div><strong>{datos.productos.length}</strong><span>Productos</span></div></div>
        <div className="tarjeta estadistica"><div className="estadistica__icono" style={{ background: 'var(--verde-suave)' }}>🔨</div><div><strong>{datos.subastas.filter(s => s.estado === 'activa').length}</strong><span>Subastas activas</span></div></div>
        <div className="tarjeta estadistica"><div className="estadistica__icono" style={{ background: 'var(--rojo-suave)' }}>💰</div><div><strong>{datos.pujas.length}</strong><span>Pujas totales</span></div></div>
      </div>
      <div className="tarjeta">
        <div className="pestanas" role="tablist">
          {[['usuarios', 'Usuarios'], ['productos', 'Productos'], ['subastas', 'Subastas']].map(([clave, texto]) => (
            <button key={clave} role="tab" className={`pestana ${pestana === clave ? 'activa' : ''}`} onClick={() => setPestana(clave)}>{texto}</button>
          ))}
        </div>
        <TablaDatos columnas={tablas[pestana].columnas} filas={tablas[pestana].filas} />
      </div>
      <ModalConfirmacion abierto={!!accion} titulo="Confirmar acción" mensaje={accion?.texto} onConfirmar={ejecutarAccion} onCancelar={() => setAccion(null)} />
    </>
  );
}
