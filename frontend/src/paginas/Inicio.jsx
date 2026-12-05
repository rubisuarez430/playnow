import { Link } from 'react-router-dom';
import { useDatos } from '../contexto/DatosContext';
import TarjetaSubasta from '../componentes/TarjetaSubasta';

/** Página principal para visitantes */
export default function Inicio() {
  const { datos } = useDatos();
  const activas = datos.subastas.filter(s => s.estado === 'activa');
  const terminanPronto = [...activas].sort((a, b) => a.fin - b.fin).slice(0, 3);

  return (
    <>
      <section className="hero">
        <div style={{ position: 'relative', zIndex: 1 }}>
          <h1>Puja, compite y <em>gana</em> lo que buscas</h1>
          <p>PlayNow es la plataforma de subastas en línea donde publicas tus productos, creas subastas y pujas en tiempo real hasta que gana la mejor oferta.</p>
          <div className="hero__acciones">
            <Link to="/subastas" className="btn btn--dorado">Explorar subastas</Link>
            <Link to="/registro" className="btn btn--borde" style={{ color: '#fff', borderColor: '#fff' }}>Crear cuenta gratis</Link>
          </div>
          <div className="cifras">
            <div><strong>{activas.length}</strong><span>subastas activas</span></div>
            <div><strong>{datos.usuarios.length}</strong><span>usuarios registrados</span></div>
            <div><strong>{datos.pujas.length}</strong><span>pujas realizadas</span></div>
          </div>
        </div>
        <svg className="hero__ilustracion" viewBox="0 0 240 240" aria-hidden="true">
          <circle cx="120" cy="120" r="110" fill="rgba(255,255,255,0.05)" />
          <g transform="rotate(-35 120 110)">
            <rect x="65" y="55" width="100" height="44" rx="10" fill="#C9A227" />
            <rect x="108" y="99" width="16" height="95" rx="8" fill="#F7F3EA" />
          </g>
          <rect x="55" y="185" width="110" height="18" rx="9" fill="#C9A227" />
          <circle cx="185" cy="70" r="6" fill="#C8372D" />
        </svg>
      </section>

      <section className="seccion">
        <div className="seccion__titulo"><h2>Terminan pronto</h2><Link to="/subastas">Ver todas →</Link></div>
        <div className="rejilla rejilla--3">
          {terminanPronto.map(s => <TarjetaSubasta key={s.id} subasta={s} />)}
        </div>
      </section>

      <section className="seccion">
        <h2 style={{ marginBottom: '1.2rem' }}>¿Cómo funciona?</h2>
        <div className="rejilla rejilla--3 pasos">
          <div className="tarjeta paso"><h3>Crea tu cuenta</h3><p>Regístrate con tu correo en menos de un minuto.</p></div>
          <div className="tarjeta paso"><h3>Publica o encuentra</h3><p>Sube tus productos o explora las subastas activas por categoría.</p></div>
          <div className="tarjeta paso"><h3>Puja y gana</h3><p>Ofrece más que los demás antes de que termine el tiempo.</p></div>
        </div>
      </section>
    </>
  );
}
