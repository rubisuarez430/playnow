/* =========================================================
   PlayNow - Componente principal y rutas de la aplicación
   ========================================================= */
import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './contexto/AuthContext';
import { AvisosProvider } from './contexto/AvisosContext';
import { DatosProvider } from './contexto/DatosContext';
import Avisos from './componentes/Avisos';
import BarraNavegacion from './componentes/BarraNavegacion';
import PiePagina from './componentes/PiePagina';
import RutaProtegida from './componentes/RutaProtegida';
import CrearSubasta from './paginas/CrearSubasta';
import Dashboard from './paginas/Dashboard';
import DetalleSubasta from './paginas/DetalleSubasta';
import Error403 from './paginas/Error403';
import Error404 from './paginas/Error404';
import Historial from './paginas/Historial';
import Inicio from './paginas/Inicio';
import ListaSubastas from './paginas/ListaSubastas';
import Login from './paginas/Login';
import Notificaciones from './paginas/Notificaciones';
import PanelAdmin from './paginas/PanelAdmin';
import Perfil from './paginas/Perfil';
import PublicarProducto from './paginas/PublicarProducto';
import Registro from './paginas/Registro';

/** Envuelve una página para que solo la vea el rol indicado */
const soloCliente = pagina => <RutaProtegida rol="cliente">{pagina}</RutaProtegida>;

export default function App() {
  return (
    <DatosProvider>
      <AuthProvider>
        <AvisosProvider>
          <BrowserRouter basename={import.meta.env.BASE_URL}>
            <BarraNavegacion />
            <main className="contenedor">
              <Routes>
                {/* Rutas públicas */}
                <Route path="/" element={<Inicio />} />
                <Route path="/subastas" element={<ListaSubastas />} />
                <Route path="/subasta/:id" element={<DetalleSubasta />} />
                <Route path="/login" element={<Login />} />
                <Route path="/registro" element={<Registro />} />

                {/* Rutas del cliente */}
                <Route path="/dashboard" element={soloCliente(<Dashboard />)} />
                <Route path="/publicar" element={soloCliente(<PublicarProducto />)} />
                <Route path="/crear-subasta" element={soloCliente(<CrearSubasta />)} />
                <Route path="/historial" element={soloCliente(<Historial />)} />
                <Route path="/notificaciones" element={soloCliente(<Notificaciones />)} />

                {/* Rutas para cualquier usuario con sesión */}
                <Route path="/perfil" element={<RutaProtegida><Perfil /></RutaProtegida>} />

                {/* Ruta del administrador */}
                <Route path="/admin" element={<RutaProtegida rol="admin"><PanelAdmin /></RutaProtegida>} />

                <Route path="/403" element={<Error403 />} />
                <Route path="*" element={<Error404 />} />
              </Routes>
            </main>
            <PiePagina />
            <Avisos />
          </BrowserRouter>
        </AvisosProvider>
      </AuthProvider>
    </DatosProvider>
  );
}
