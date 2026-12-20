import { createContext, useContext, useEffect, useState } from 'react';
import { authService } from '../services/authService';

const AuthContext = createContext(null);
const TOKEN_KEY = 'markethub_token';

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem(TOKEN_KEY);
    if (!token) {
      setLoading(false);
      return;
    }

    authService
      .me()
      .then((res) => setUser(res.data?.data || null))
      .catch(() => {
        localStorage.removeItem(TOKEN_KEY);
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, []);

  const login = async (credentials) => {
    const res = await authService.login(credentials);
    const payload = res.data?.data;
    if (payload?.accessToken) {
      localStorage.setItem(TOKEN_KEY, payload.accessToken);
      setUser(payload.user);
    }
    return payload;
  };

  const register = async (data) => {
    const res = await authService.register(data);
    const payload = res.data?.data;
    if (payload?.accessToken) {
      localStorage.setItem(TOKEN_KEY, payload.accessToken);
      setUser(payload.user);
    }
    return payload;
  };

  const logout = async () => {
    try {
      await authService.logout();
    } catch {
      // Proceed with local logout even if network request fails
    } finally {
      localStorage.removeItem(TOKEN_KEY);
      setUser(null);
    }
  };

  const roles = user?.roles || [];
  const hasRole = (role) => roles.includes(role);
  const hasAnyRole = (allowedRoles) =>
    !allowedRoles || allowedRoles.length === 0 || allowedRoles.some((r) => roles.includes(r));

  return (
    <AuthContext.Provider
      value={{
        user,
        roles,
        loading,
        isAuthenticated: Boolean(user),
        hasRole,
        hasAnyRole,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
