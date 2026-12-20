import { useState } from 'react';

/** Cards shown at first and added with each "Ver más" */
const PAGE_SIZE = 9;
import { useData } from '../context/DataContext';
import { CATEGORY_NAMES } from '../data/categories';
import AuctionCard from '../components/AuctionCard';

/** Auction list with search box and filters */
export default function AuctionList() {
  const { data } = useData();
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('');
  const [status, setStatus] = useState('active');
  const [visible, setVisible] = useState(PAGE_SIZE);

  /** Every change of filter starts again from the first page */
  const changeFilter = setter => event => { setter(event.target.value); setVisible(PAGE_SIZE); };

  const list = data.auctions.filter(a => {
    const product = data.products.find(p => p.id === a.productId);
    return product
      && (!status || a.status === status)
      && (!category || product.category === category)
      && product.name.toLowerCase().includes(search.toLowerCase());
  }).sort((a, b) => a.end - b.end);

  return (
    <>
      <div className="page-header"><h1>Subastas</h1><p>Encuentra productos y puja antes de que termine el tiempo.</p></div>
      <div className="filters">
        <input type="search" placeholder="Buscar por nombre..." aria-label="Buscar subasta" value={search} onChange={changeFilter(setSearch)} />
        <select aria-label="Filtrar por categoría" value={category} onChange={changeFilter(setCategory)}>
          <option value="">Todas las categorías</option>
          {Object.entries(CATEGORY_NAMES).map(([key, name]) => <option key={key} value={key}>{name}</option>)}
        </select>
        <select aria-label="Filtrar por estado" value={status} onChange={changeFilter(setStatus)}>
          <option value="active">Activas</option>
          <option value="finished">Finalizadas</option>
          <option value="">Todas</option>
        </select>
      </div>
      <div className="grid grid--3">
        {list.length > 0
          ? list.slice(0, visible).map(a => <AuctionCard key={a.id} auction={a} />)
          : <div className="card empty" style={{ gridColumn: '1/-1' }}><p>No se encontraron subastas con esos filtros.</p></div>}
      </div>
      {list.length > visible && (
        <div className="load-more">
          <button className="btn btn--outline" onClick={() => setVisible(visible + PAGE_SIZE)}>
            Ver más ({list.length - visible} restantes)
          </button>
        </div>
      )}
    </>
  );
}
