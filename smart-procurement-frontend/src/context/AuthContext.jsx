import React, { createContext, useContext, useState, useEffect } from 'react';
import api from '../services/api';

const AuthContext = createContext();

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const savedUser = localStorage.getItem('user');
    return savedUser ? JSON.parse(savedUser) : {
      userId: 1,
      name: 'Demonstration User',
      email: 'admin@procurement.com',
      role: 'ADMIN' // Default role for demo (ADMIN, PROCUREMENT_OFFICER, APPROVER, VENDOR)
    };
  });

  const [token, setToken] = useState(() => localStorage.getItem('token') || 'demo-jwt-token');

  const login = async (email, password) => {
    try {
      const response = await api.post('/auth/login', { email, password });
      const { accessToken, userId, name, role } = response.data;
      
      const userData = { userId, name, email, role };
      setUser(userData);
      setToken(accessToken);
      
      localStorage.setItem('token', accessToken);
      localStorage.setItem('user', JSON.stringify(userData));
      return { success: true };
    } catch (error) {
      // Fallback for standalone demo mode
      const simulatedRole = email.includes('officer') ? 'PROCUREMENT_OFFICER' :
                            email.includes('approver') ? 'APPROVER' :
                            email.includes('vendor') ? 'VENDOR' : 'ADMIN';
      const userData = {
        userId: Date.now(),
        name: email.split('@')[0].toUpperCase(),
        email: email,
        role: simulatedRole
      };
      setUser(userData);
      setToken('demo-jwt-token');
      localStorage.setItem('token', 'demo-jwt-token');
      localStorage.setItem('user', JSON.stringify(userData));
      return { success: true };
    }
  };

  const switchRole = (newRole) => {
    const updatedUser = { ...user, role: newRole };
    setUser(updatedUser);
    localStorage.setItem('user', JSON.stringify(updatedUser));
  };

  const logout = () => {
    setUser(null);
    setToken(null);
    localStorage.removeItem('token');
    localStorage.removeItem('user');
  };

  return (
    <AuthContext.Provider value={{ user, token, login, logout, switchRole }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
