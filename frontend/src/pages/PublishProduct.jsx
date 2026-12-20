import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useData } from '../context/DataContext';
import { useToast } from '../context/ToastContext';
import { CATEGORY_NAMES } from '../data/categories';

/** Photo limits, the same ones the server and the database check */
export const IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/webp'];
export const IMAGE_MAX_BYTES = 2 * 1024 * 1024;

/** Returns an error message for an invalid photo, or '' when it can be uploaded */
export function validateImage(file) {
  if (!file) return '';
  if (!IMAGE_TYPES.includes(file.type)) return 'La foto debe ser JPG, PNG o WEBP.';
  if (file.size > IMAGE_MAX_BYTES) return 'La foto no puede pesar más de 2 MB.';
  return '';
}

/** Form to publish a product (RF04). The seller is the logged-in user (taken from the token by the server). */
export default function PublishProduct() {
  const { actions } = useData();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const [product, setProduct] = useState({ name: '', description: '', startingPrice: '', category: '', imageUrl: '' });
  const [imageFile, setImageFile] = useState(null);
  const [preview, setPreview] = useState('');
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  // Preview of the chosen photo; the temporary address is released when it changes
  useEffect(() => {
    if (!imageFile) { setPreview(''); return undefined; }
    const url = URL.createObjectURL(imageFile);
    setPreview(url);
    return () => URL.revokeObjectURL(url);
  }, [imageFile]);

  const handleChange = e => setProduct({ ...product, [e.target.name]: e.target.value });

  const handleFile = e => {
    const file = e.target.files?.[0] || null;
    const message = validateImage(file);
    if (message) {
      setError(message);
      setImageFile(null);
      e.target.value = '';
      return;
    }
    setError('');
    setImageFile(file);
  };

  const handleSubmit = async event => {
    event.preventDefault();
    const price = Number(product.startingPrice);
    const imageUrl = product.imageUrl.trim();
    if (!product.name.trim() || !product.description.trim() || !product.category) return setError('Completa todos los campos.');
    if (product.name.length > 150) return setError('El nombre no puede tener más de 150 caracteres.');
    if (!price || price < 1000) return setError('El precio inicial debe ser de al menos $1.000.');
    if (imageUrl && !imageUrl.startsWith('https://')) return setError('La URL de la imagen debe empezar por https://');
    setError('');
    setSending(true);
    try {
      // The API validates the data again, stores the product and then the photo (if there is one)
      await actions.createProduct({
        name: product.name.trim(), description: product.description.trim(), startingPrice: price,
        category: product.category, imageUrl: imageFile ? null : (imageUrl || null)
      }, imageFile);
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
          <div className="field">
            <label htmlFor="image">Foto del producto (opcional)</label>
            <input id="image" name="image" type="file" accept={IMAGE_TYPES.join(',')} onChange={handleFile} />
            <small>JPG, PNG o WEBP de máximo 2 MB. Si no subes foto, se muestra el ícono de la categoría.</small>
            {preview && <div className="image-preview"><img src={preview} alt="Vista previa de la foto" /></div>}
          </div>
          {!imageFile && (
            <div className="field"><label htmlFor="imageUrl">O la dirección de una imagen (opcional)</label><input id="imageUrl" name="imageUrl" placeholder="https://..." value={product.imageUrl} onChange={handleChange} /></div>
          )}
          {error && <span className="error-message">{error}</span>}
          <button className="btn btn--primary" type="submit" disabled={sending}>{sending ? 'Publicando…' : 'Publicar producto'}</button>
        </form>
      </div>
    </>
  );
}
