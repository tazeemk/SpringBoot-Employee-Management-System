import React, { createContext, useContext, useState } from 'react';
import { login as apiLogin, logout as apiLogout } from '../api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const stored = sessionStorage.getItem('cwms_user');
    return stored ? JSON.parse(stored) : null;
  });

  const login = async (username, password) => {
    await apiLogin(username, password);
    const u = { username };
    setUser(u);
    return u;
  };

  const logout = () => {
    apiLogout();
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
