/* =========================================================
   Contexto de avisos: mensajes temporales de éxito o error
   ========================================================= */
import { createContext, useCallback, useContext, useState } from 'react';

const AvisosContext = createContext(null);

export function AvisosProvider({ children }) {
  const [avisos, setAvisos] = useState([]);

  const aviso = useCallback((mensaje, tipo = 'info') => {
    const id = Date.now() + Math.random();
    setAvisos(lista => [...lista, { id, mensaje, tipo }]);
    setTimeout(() => setAvisos(lista => lista.filter(a => a.id !== id)), 3800);
  }, []);

  return (
    <AvisosContext.Provider value={{ avisos, aviso }}>
      {children}
    </AvisosContext.Provider>
  );
}

export const useAvisos = () => useContext(AvisosContext);
