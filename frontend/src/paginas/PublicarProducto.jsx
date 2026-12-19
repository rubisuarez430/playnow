import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../contexto/AuthContext';
import { useDatos } from '../contexto/DatosContext';
import { useAvisos } from '../contexto/AvisosContext';
import { NOMBRES_CATEGORIA } from '../datos/datosIniciales';

/** Formulario para publicar un producto (RF04) */
export default function PublicarProducto() {
  const { usuario } = useAuth();
  const { acciones } = useDatos();
  const { aviso } = useAvisos();
  const navegar = useNavigate();
  const [producto, setProducto] = useState({ nombre: '', descripcion: '', precioInicial: '', categoria: '', imagenUrl: '' });
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  const cambiarCampo = e => setProducto({ ...producto, [e.target.name]: e.target.value });

  const manejarEnvio = async evento => {
    evento.preventDefault();
    const precio = Number(producto.precioInicial);
    if (!producto.nombre.trim() || !producto.descripcion.trim() || !producto.categoria) return setError('Completa todos los campos.');
    if (producto.nombre.length > 150) return setError('El nombre no puede tener más de 150 caracteres.');
    if (!precio || precio < 1000) return setError('El precio inicial debe ser de al menos $1.000.');
    setError('');
    setEnviando(true);
    try {
      // La API valida de nuevo los datos y guarda el producto en la base de datos
      await acciones.publicarProducto({
        nombre: producto.nombre.trim(), descripcion: producto.descripcion.trim(), precioInicial: precio,
        categoria: producto.categoria, imagenUrl: producto.imagenUrl.trim() || null, idVendedor: usuario.id
      });
      aviso('Producto publicado. Ahora puedes crear su subasta.', 'exito');
      navegar('/crear-subasta');
    } catch (e) {
      setError(e.message);
    } finally {
      setEnviando(false);
    }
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
          <div className="campo"><label htmlFor="imagenUrl">URL de la imagen (opcional)</label><input id="imagenUrl" name="imagenUrl" placeholder="https://..." value={producto.imagenUrl} onChange={cambiarCampo} /><small>Si no la escribes, se muestra el ícono de la categoría.</small></div>
          {error && <span className="mensaje-error">{error}</span>}
          <button className="btn btn--primario" type="submit" disabled={enviando}>{enviando ? 'Publicando…' : 'Publicar producto'}</button>
        </form>
      </div>
    </>
  );
}
