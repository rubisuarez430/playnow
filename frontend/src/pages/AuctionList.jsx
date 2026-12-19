import { useState } from 'react';
import { useData } from '../context/DataContext';
import { CATEGORY_NAMES } from '../data/categories';
import AuctionCard from '../components/AuctionCard';

/** Auction list with search box and filters */
export default function AuctionList() {
  const { data } = useData();
  const [search, setSearch] = useState('');
  const [category, setCategory] = useState('');
  const [status, setStatus] = useState('active');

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
        <input type="search" placeholder="Buscar por nombre..." aria-label="Buscar subasta" value={search} onChange={e => setSearch(e.target.value)} />
        <select aria-label="Filtrar por categoría" value={category} onChange={e => setCategory(e.target.value)}>
          <option value="">Todas las categorías</option>
          {Object.entries(CATEGORY_NAMES).map(([key, name]) => <option key={key} value={key}>{name}</option>)}
        </select>
        <select aria-label="Filtrar por estado" value={status} onChange={e => setStatus(e.target.value)}>
          <option value="active">Activas</option>
          <option value="finished">Finalizadas</option>
          <option value="">Todas</option>
        </select>
      </div>
      <div className="grid grid--3">
        {list.length > 0
          ? list.map(a => <AuctionCard key={a.id} auction={a} />)
          : <div className="card empty" style={{ gridColumn: '1/-1' }}><p>No se encontraron subastas con esos filtros.</p></div>}
      </div>
    </>
  );
}
