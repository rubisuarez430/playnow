import { Link } from 'react-router-dom';
import { useData } from '../context/DataContext';
import AuctionCard from '../components/AuctionCard';

/** Landing page for visitors */
export default function Home() {
  const { data } = useData();
  const active = data.auctions.filter(a => a.status === 'active');
  const endingSoon = [...active].sort((a, b) => a.end - b.end).slice(0, 3);

  return (
    <>
      <section className="hero">
        <div style={{ position: 'relative', zIndex: 1 }}>
          <h1>Puja, compite y <em>gana</em> lo que buscas</h1>
          <p>PlayNow es la plataforma de subastas en línea donde publicas tus productos, creas subastas y pujas en tiempo real hasta que gana la mejor oferta.</p>
          <div className="hero__actions">
            <Link to="/auctions" className="btn btn--gold">Explorar subastas</Link>
            <Link to="/register" className="btn btn--outline" style={{ color: '#fff', borderColor: '#fff' }}>Crear cuenta gratis</Link>
          </div>
          <div className="stats">
            <div><strong>{data.stats.activeAuctions}</strong><span>subastas activas</span></div>
            <div><strong>{data.stats.users}</strong><span>usuarios registrados</span></div>
            <div><strong>{data.stats.bids}</strong><span>pujas realizadas</span></div>
          </div>
        </div>
        <svg className="hero__illustration" viewBox="0 0 240 240" aria-hidden="true">
          <circle cx="120" cy="120" r="110" fill="rgba(255,255,255,0.05)" />
          <g transform="rotate(-35 120 110)">
            <rect x="65" y="55" width="100" height="44" rx="10" fill="#C9A227" />
            <rect x="108" y="99" width="16" height="95" rx="8" fill="#F7F3EA" />
          </g>
          <rect x="55" y="185" width="110" height="18" rx="9" fill="#C9A227" />
          <circle cx="185" cy="70" r="6" fill="#C8372D" />
        </svg>
      </section>

      <section className="section">
        <div className="section__title"><h2>Terminan pronto</h2><Link to="/auctions">Ver todas →</Link></div>
        <div className="grid grid--3">
          {endingSoon.map(a => <AuctionCard key={a.id} auction={a} />)}
        </div>
      </section>

      <section className="section">
        <h2 style={{ marginBottom: '1.2rem' }}>¿Cómo funciona?</h2>
        <div className="grid grid--3 steps">
          <div className="card step"><h3>Crea tu cuenta</h3><p>Regístrate con tu correo en menos de un minuto.</p></div>
          <div className="card step"><h3>Publica o encuentra</h3><p>Sube tus productos o explora las subastas activas por categoría.</p></div>
          <div className="card step"><h3>Puja y gana</h3><p>Ofrece más que los demás antes de que termine el tiempo.</p></div>
        </div>
      </section>
    </>
  );
}
