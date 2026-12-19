/* =========================================================
   Authentication context: logged-in user and role.
   Registration and login are validated by the API.
   ========================================================= */
import { createContext, useContext } from 'react';
import { api } from '../api/client';
import { mapUser } from '../data/mappers';
import { useData } from './DataContext';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const { data, sessionUserId, openSession } = useData();
  const user = data.users.find(u => u.id === sessionUserId) || null;

  /** Checks email and password with the API; returns { error } or { user } */
  const login = async (email, password) => {
    try {
      const response = await api.login(email.trim(), password);
      const loggedUser = mapUser(response.user);
      await openSession(loggedUser.id);
      return { user: loggedUser };
    } catch (e) {
      return { error: e.message };
    }
  };

  /** Registers a new client (RF01); the API checks that the email is not taken (RF03) */
  const register = async newUser => {
    try {
      const created = await api.register(newUser);
      await openSession(created.userId);
      return null;
    } catch (e) {
      return e.message;
    }
  };

  const logout = () => { openSession(null); };

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
