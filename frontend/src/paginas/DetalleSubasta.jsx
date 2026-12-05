import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import { useAvisos } from '../contexto/AvisosContext';
import { siguienteId } from '../datos/almacen';
import { NOMBRES_CATEGORIA } from '../datos/datosIniciales';
import { fechaCorta, moneda, nombreCompleto } from '../utilidades/formato';
import CuentaRegresiva from '../componentes/CuentaRegresiva';
import FormularioPuja from '../componentes/FormularioPuja';
import ImagenProducto from '../componentes/ImagenProducto';
import Insignia from '../componentes/Insignia';
import ModalConfirmacion from '../componentes/ModalConfirmacion';
import TablaPujas from '../componentes/TablaPujas';
import Error404 from './Error404';

/** Detalle de una subasta: producto, cuenta regresiva, pujas (RF06, RF07) */
export default function DetalleSubasta() {
  const { id } = useParams();
  const { datos, actualizar } = useDatos();
  const { usuario } = useAuth();
  const { aviso } = useAvisos();
  const [confirmarCierre, setConfirmarCierre] = useState(false);

  const subasta = datos.subastas.find(s => s.id === Number(id));
  if (!subasta) return <Error404 />;
  const producto = datos.productos.find(p => p.id === subasta.idProducto);
  const vendedor = datos.usuarios.find(u => u.id === producto.idVendedor);
  const pujas = datos.pujas.filter(p => p.idSubasta === subasta.id).sort((a, b) => b.monto - a.monto);

  /** Registra la puja y avisa al vendedor y a quien tenía la puja más alta (RF08) */
  const registrarPuja = monto => {
    const anterior = pujas[0];
    actualizar(d => {
      const notificaciones = [...d.notificaciones];
      const notificar = (idUsuario, tipo, mensaje) =>
        notificaciones.push({ id: siguienteId(notificaciones), idUsuario, tipo, mensaje, fecha: Date.now(), leida: false });
      if (anterior && anterior.idUsuario !== usuario.id) notificar(anterior.idUsuario, 'Puja superada', `Tu puja en "${producto.nombre}" fue superada.`);
      notificar(producto.idVendedor, 'Nueva puja', `Recibiste una puja de ${moneda(monto)} en "${producto.nombre}".`);
      return {
        ...d,
        pujas: [...d.pujas, { id: siguienteId(d.pujas), idSubasta: subasta.id, idUsuario: usuario.id, monto, fecha: Date.now() }],
        subastas: d.subastas.map(s => (s.id === subasta.id ? { ...s, precioActual: monto } : s)),
        notificaciones
      };
    });
    aviso(`¡Puja de ${moneda(monto)} registrada!`, 'exito');
  };

  /** El administrador cierra la subasta antes de tiempo (RF12) */
  const cerrarSubasta = () => {
    actualizar(d => ({ ...d, subastas: d.subastas.map(s => (s.id === subasta.id ? { ...s, fin: Date.now() - 1 } : s)) }));
    setConfirmarCierre(false);
    aviso('Subasta cerrada y ganador declarado.', 'exito');
  };

  let panel;
  if (subasta.estado === 'finalizada') {
    const ganador = datos.usuarios.find(u => u.id === subasta.idGanador);
    panel = <p className="mt-1"><strong>Subasta finalizada.</strong> {ganador ? `Ganador: ${nombreCompleto(ganador)}` : 'Sin ofertas.'}</p>;
  } else if (!usuario) {
    panel = (<><p className="mt-1 texto-suave">Inicia sesión para participar en esta subasta.</p>
      <Link to="/login" className="btn btn--dorado btn--bloque mt-1">Iniciar sesión para pujar</Link></>);
  } else if (usuario.rol === 'admin') {
    panel = <button className="btn btn--peligro btn--bloque mt-1" onClick={() => setConfirmarCierre(true)}>Cerrar subasta y declarar ganador</button>;
  } else if (usuario.id === producto.idVendedor) {
    panel = <p className="mt-1 texto-suave">Esta es tu subasta. No puedes pujar en tus propios productos.</p>;
  } else {
    panel = <FormularioPuja key={subasta.precioActual} subasta={subasta} onPujar={registrarPuja} />;
  }

  return (
    <>
      <div className="migas"><Link to="/subastas">Subastas</Link> / {producto.nombre}</div>
      <div className="detalle">
        <div>
          <div style={{ position: 'relative' }}>
            <ImagenProducto categoria={producto.categoria} clase="detalle__imagen" />
            <span className="insignia-flotante"><Insignia subasta={subasta} /></span>
          </div>
          <div className="tarjeta mt-1">
            <h2>{producto.nombre}</h2>
            <p className="mt-1">{producto.descripcion}</p>
            <dl className="datos-lista">
              <dt>Categoría</dt><dd>{NOMBRES_CATEGORIA[producto.categoria]}</dd>
              <dt>Vendedor</dt><dd>{nombreCompleto(vendedor)}</dd>
              <dt>Precio inicial</dt><dd>{moneda(producto.precioInicial)}</dd>
              <dt>Incremento mínimo</dt><dd>{moneda(subasta.incrementoMinimo)}</dd>
              <dt>Cierra</dt><dd>{fechaCorta(subasta.fin)}</dd>
            </dl>
          </div>
        </div>
        <aside className="tarjeta panel-puja">
          <span className="texto-suave">{subasta.estado === 'activa' ? 'Puja actual' : 'Precio final'}</span>
          <div className="precio-grande">{moneda(subasta.precioActual)}</div>
          <CuentaRegresiva fin={subasta.fin} />
          {panel}
          <h3 className="mt-2">Historial de pujas ({pujas.length})</h3>
          <TablaPujas pujas={pujas} usuarios={datos.usuarios} />
        </aside>
      </div>
      <ModalConfirmacion
        abierto={confirmarCierre}
        titulo="Cerrar subasta"
        mensaje="¿Cerrar esta subasta ahora? Esta acción no se puede deshacer."
        textoConfirmar="Cerrar subasta"
        onConfirmar={cerrarSubasta}
        onCancelar={() => setConfirmarCierre(false)}
      />
    </>
  );
}
