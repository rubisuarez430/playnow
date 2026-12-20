import { render, screen } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { describe, expect, it, vi } from 'vitest';
import ProtectedRoute from './ProtectedRoute';

let currentUser = null;
vi.mock('../context/AuthContext', () => ({ useAuth: () => ({ user: currentUser }) }));

function renderAt(role) {
  return render(
    <MemoryRouter initialEntries={['/private']}>
      <Routes>
        <Route path="/private" element={<ProtectedRoute role={role}><p>Contenido privado</p></ProtectedRoute>} />
        <Route path="/login" element={<p>Pantalla de login</p>} />
        <Route path="/403" element={<p>Acceso restringido</p>} />
        <Route path="/admin" element={<p>Panel admin</p>} />
      </Routes>
    </MemoryRouter>
  );
}

describe('ProtectedRoute', () => {
  it('sends visitors without a session to the login', () => {
    currentUser = null;
    renderAt('client');
    expect(screen.getByText('Pantalla de login')).toBeInTheDocument();
  });

  it('shows the page when the role matches', () => {
    currentUser = { id: 2, role: 'client' };
    renderAt('client');
    expect(screen.getByText('Contenido privado')).toBeInTheDocument();
  });

  it('blocks a client from the administrator page', () => {
    currentUser = { id: 2, role: 'client' };
    renderAt('admin');
    expect(screen.getByText('Acceso restringido')).toBeInTheDocument();
  });

  it('sends the administrator to the admin panel from client pages', () => {
    currentUser = { id: 1, role: 'admin' };
    renderAt('client');
    expect(screen.getByText('Panel admin')).toBeInTheDocument();
  });
});
