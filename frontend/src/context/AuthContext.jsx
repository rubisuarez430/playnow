/* =========================================================
   Authentication context: logged-in user and role.
   Login and registration are validated by the API, which
   returns a signed token (JWT) that goes with every request.
   ========================================================= */
import { createContext, useContext } from 'react';
import { api } from '../api/client';
import { mapUser } from '../data/mappers';
import { useData } from './DataContext';

const AuthContext = createContext(null);

/** Converts the login/registration response into the session saved in the browser */
const toSession = response => ({ token: response.token, expiresAt: response.expiresAt, user: mapUser(response.user) });

export function AuthProvider({ children }) {
  const { session, openSession } = useData();
  const user = session?.user || null;

  /** Checks email and password with the API; returns { error } or { user } */
  const login = async (email, password) => {
    try {
      const next = toSession(await api.login(email.trim(), password));
      await openSession(next);
      return { user: next.user };
    } catch (e) {
      return { error: e.message };
    }
  };

  /** Registers a new client (RF01); the API checks that the email is not taken (RF03) */
  const register = async newUser => {
    try {
      await openSession(toSession(await api.register(newUser)));
      return null;
    } catch (e) {
      return e.message;
    }
  };

  const logout = () => openSession(null);

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
