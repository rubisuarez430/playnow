import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import { useAvisos } from '../contexto/AvisosContext';
import { siguienteId } from '../datos/almacen';
import { NOMBRES_CATEGORIA } from '../datos/datosIniciales';

/** Formulario para publicar un producto (RF04) */
export default function PublicarProducto() {
  const { usuario } = useAuth();
  const { actualizar } = useDatos();
  const { aviso } = useAvisos();
  const navegar = useNavigate();
  const [producto, setProducto] = useState({ nombre: '', descripcion: '', precioInicial: '', categoria: '' });
  const [error, setError] = useState('');

  const cambiarCampo = e => setProducto({ ...producto, [e.target.name]: e.target.value });

  const manejarEnvio = evento => {
    evento.preventDefault();
    const precio = Number(producto.precioInicial);
    if (!producto.nombre.trim() || !producto.descripcion.trim() || !producto.categoria) return setError('Completa todos los campos.');
    if (producto.nombre.length > 150) return setError('El nombre no puede tener más de 150 caracteres.');
    if (!precio || precio < 1000) return setError('El precio inicial debe ser de al menos $1.000.');
    actualizar(d => ({
      ...d,
      productos: [...d.productos, {
        id: siguienteId(d.productos), nombre: producto.nombre.trim(), descripcion: producto.descripcion.trim(),
        precioInicial: precio, categoria: producto.categoria, idVendedor: usuario.id
      }]
    }));
    aviso('Producto publicado. Ahora puedes crear su subasta.', 'exito');
    navegar('/crear-subasta');
  };

  return (
    <>
      <div className="encabezado-pagina"><h1>Publicar producto</h1><p>Describe tu producto. Después podrás crear una subasta con él.</p></div>
      <div className="tarjeta" style={{ maxWidth: 720 }}>
        <form className="formulario" onSubmit={manejarEnvio} noValidate>
          <div className="campo"><label htmlFor="nombre">Nombre del producto</label><input id="nombre" name="nombre" maxLength={150} value={producto.nombre} onChange={cambiarCampo} /></div>
          <div className="campo"><label htmlFor="descripcion">Descripción</label><textarea id="descripcion" name="descripcion" placeholder="Estado, características, tiempo de uso..." value={producto.descripcion} onChange={cambiarCampo} /></div>
          <div className="fila-campos">
            <div className="campo"><label htmlFor="precioInicial">Precio inicial (COP)</label><input id="precioInicial" name="precioInicial" type="number" min="1000" step="1000" value={producto.precioInicial} onChange={cambiarCampo} /></div>
            <div className="campo">
              <label htmlFor="categoria">Categoría</label>
              <select id="categoria" name="categoria" value={producto.categoria} onChange={cambiarCampo}>
                <option value="">Selecciona...</option>
                {Object.entries(NOMBRES_CATEGORIA).map(([clave, nombre]) => <option key={clave} value={clave}>{nombre}</option>)}
              </select>
            </div>
          </div>
          <div className="campo"><label htmlFor="imagen">Imagen del producto</label><input id="imagen" type="file" accept="image/*" /><small>Formatos JPG o PNG.</small></div>
          {error && <span className="mensaje-error">{error}</span>}
          <button className="btn btn--primario" type="submit">Publicar producto</button>
        </form>
      </div>
    </>
  );
}
