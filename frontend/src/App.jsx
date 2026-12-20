/* =========================================================
   PlayNow - Root component and application routes
   ========================================================= */
import { BrowserRouter, Route, Routes, useLocation } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { DataProvider } from './context/DataContext';
import { ToastProvider } from './context/ToastContext';
import ErrorBoundary from './components/ErrorBoundary';
import Footer from './components/Footer';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';
import Toasts from './components/Toasts';
import AdminPanel from './pages/AdminPanel';
import AuctionDetail from './pages/AuctionDetail';
import AuctionList from './pages/AuctionList';
import CreateAuction from './pages/CreateAuction';
import Dashboard from './pages/Dashboard';
import Forbidden from './pages/Forbidden';
import History from './pages/History';
import Home from './pages/Home';
import Login from './pages/Login';
import NotFound from './pages/NotFound';
import Notifications from './pages/Notifications';
import Profile from './pages/Profile';
import PublishProduct from './pages/PublishProduct';
import Register from './pages/Register';

/** Wraps a page so that only clients can see it */
const clientOnly = page => <ProtectedRoute role="client">{page}</ProtectedRoute>;

/** Restarts the error boundary when the user goes to another screen */
function ScreenErrorBoundary({ children }) {
  const location = useLocation();
  return <ErrorBoundary key={location.pathname}>{children}</ErrorBoundary>;
}

export default function App() {
  return (
    <DataProvider>
      <AuthProvider>
        <ToastProvider>
          <BrowserRouter basename={import.meta.env.BASE_URL}>
            <Navbar />
            <main className="container">
              <ScreenErrorBoundary>
              <Routes>
                {/* Public routes */}
                <Route path="/" element={<Home />} />
                <Route path="/auctions" element={<AuctionList />} />
                <Route path="/auctions/:id" element={<AuctionDetail />} />
                <Route path="/login" element={<Login />} />
                <Route path="/register" element={<Register />} />

                {/* Client routes */}
                <Route path="/dashboard" element={clientOnly(<Dashboard />)} />
                <Route path="/publish" element={clientOnly(<PublishProduct />)} />
                <Route path="/create-auction" element={clientOnly(<CreateAuction />)} />
                <Route path="/history" element={clientOnly(<History />)} />
                <Route path="/notifications" element={clientOnly(<Notifications />)} />

                {/* Any logged-in user */}
                <Route path="/profile" element={<ProtectedRoute><Profile /></ProtectedRoute>} />

                {/* Administrator route */}
                <Route path="/admin" element={<ProtectedRoute role="admin"><AdminPanel /></ProtectedRoute>} />

                <Route path="/403" element={<Forbidden />} />
                <Route path="*" element={<NotFound />} />
              </Routes>
              </ScreenErrorBoundary>
            </main>
            <Footer />
            <Toasts />
          </BrowserRouter>
        </ToastProvider>
      </AuthProvider>
    </DataProvider>
  );
}
