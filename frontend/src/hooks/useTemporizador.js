import { useEffect, useState } from 'react';
import { calcularTiempoRestante } from '../utilidades/formato';

/**
 * Hook personalizado: devuelve el tiempo restante hasta "fin"
 * y lo actualiza cada segundo (requisito RNF03).
 */
export function useTemporizador(fin) {
  const [tiempo, setTiempo] = useState(() => calcularTiempoRestante(fin));

  useEffect(() => {
    setTiempo(calcularTiempoRestante(fin));
    const intervalo = setInterval(() => setTiempo(calcularTiempoRestante(fin)), 1000);
    return () => clearInterval(intervalo); // se limpia al desmontar el componente
  }, [fin]);

  return tiempo;
}
