import { useDatos } from '../contexto/DatosContext';
import { useAvisos } from '../contexto/AvisosContext';

/** Pie de página común a todas las pantallas */
export default function PiePagina() {
  const { reiniciar } = useDatos();
  const { aviso } = useAvisos();

  const manejarReinicio = () => {
    if (!window.confirm('¿Reiniciar todos los datos de demostración?')) return;
    reiniciar();
    aviso('Datos reiniciados.', 'exito');
  };

  return (
    <footer className="pie">
      <div className="pie__contenido">
        <p><strong>PlayNow</strong> · Plataforma web de subastas en línea</p>
        <p>Proyecto formativo · Tecnología en Análisis y Desarrollo de Software · SENA</p>
        <button className="enlace-boton" type="button" onClick={manejarReinicio}>Reiniciar datos de demostración</button>
      </div>
    </footer>
  );
}
