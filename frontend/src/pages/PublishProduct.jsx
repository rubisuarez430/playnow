import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useData } from '../context/DataContext';
import { useToast } from '../context/ToastContext';
import { CATEGORY_NAMES } from '../data/categories';

/** Form to publish a product (RF04) */
export default function PublishProduct() {
  const { user } = useAuth();
  const { actions } = useData();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [product, setProduct] = useState({ name: '', description: '', startingPrice: '', category: '', imageUrl: '' });
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  const handleChange = e => setProduct({ ...product, [e.target.name]: e.target.value });

  const handleSubmit = async event => {
    event.preventDefault();
    const price = Number(product.startingPrice);
    if (!product.name.trim() || !product.description.trim() || !product.category) return setError('Completa todos los campos.');
    if (product.name.length > 150) return setError('El nombre no puede tener más de 150 caracteres.');
    if (!price || price < 1000) return setError('El precio inicial debe ser de al menos $1.000.');
    setError('');
    setSending(true);
    try {
      // The API validates the data again and stores the product in the database
      await actions.createProduct({
        name: product.name.trim(), description: product.description.trim(), startingPrice: price,
        category: product.category, imageUrl: product.imageUrl.trim() || null, sellerId: user.id
      });
      showToast('Producto publicado. Ahora puedes crear su subasta.', 'success');
      navigate('/create-auction');
    } catch (e) {
      setError(e.message);
    } finally {
      setSending(false);
    }
  };

  return (
    <>
      <div className="page-header"><h1>Publicar producto</h1><p>Describe tu producto. Después podrás crear una subasta con él.</p></div>
      <div className="card" style={{ maxWidth: 720 }}>
        <form className="form" onSubmit={handleSubmit} noValidate>
          <div className="field"><label htmlFor="name">Nombre del producto</label><input id="name" name="name" maxLength={150} value={product.name} onChange={handleChange} /></div>
          <div className="field"><label htmlFor="description">Descripción</label><textarea id="description" name="description" placeholder="Estado, características, tiempo de uso..." value={product.description} onChange={handleChange} /></div>
          <div className="field-row">
            <div className="field"><label htmlFor="startingPrice">Precio inicial (COP)</label><input id="startingPrice" name="startingPrice" type="number" min="1000" step="1000" value={product.startingPrice} onChange={handleChange} /></div>
            <div className="field">
              <label htmlFor="category">Categoría</label>
              <select id="category" name="category" value={product.category} onChange={handleChange}>
                <option value="">Selecciona...</option>
                {Object.entries(CATEGORY_NAMES).map(([key, name]) => <option key={key} value={key}>{name}</option>)}
              </select>
            </div>
          </div>
          <div className="field"><label htmlFor="imageUrl">URL de la imagen (opcional)</label><input id="imageUrl" name="imageUrl" placeholder="https://..." value={product.imageUrl} onChange={handleChange} /><small>Si no la escribes, se muestra el ícono de la categoría.</small></div>
          {error && <span className="error-message">{error}</span>}
          <button className="btn btn--primary" type="submit" disabled={sending}>{sending ? 'Publicando…' : 'Publicar producto'}</button>
        </form>
      </div>
    </>
  );
}
