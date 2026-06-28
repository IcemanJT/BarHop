import { createContext, useContext, useEffect, useMemo, useState } from "react";
import type { ReactNode } from "react";
import { apiClient } from "../api/apiClient";
import type { AuthResponse, User, UserRole } from "../types/auth";

type AuthContextValue = {
  user: User | null;
  token: string | null;
  loading: boolean;
  loginWithGoogle: (credential: string) => Promise<void>;
  updateProfile: (displayName: string) => Promise<void>;
  updateRole: (role: UserRole) => Promise<void>;
  logout: () => void;
};

const TOKEN_KEY = "barhop_token";

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(Boolean(token));

  useEffect(() => {
    if (!token) {
      setLoading(false);
      return;
    }

    apiClient
      .get<User>("/users/me")
      .then((response) => setUser(response.data))
      .catch(() => {
        localStorage.removeItem(TOKEN_KEY);
        setToken(null);
        setUser(null);
      })
      .finally(() => setLoading(false));
  }, [token]);

  function persistAuth(response: AuthResponse) {
    localStorage.setItem(TOKEN_KEY, response.token);
    setToken(response.token);
    setUser(response.user);
  }

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      token,
      loading,
      async loginWithGoogle(credential) {
        const response = await apiClient.post<AuthResponse>("/auth/google", { credential });
        persistAuth(response.data);
      },
      async updateProfile(displayName) {
        const response = await apiClient.put<User>("/users/me", { displayName });
        setUser(response.data);
      },
      async updateRole(role) {
        const response = await apiClient.put<User>("/users/me/role", { role });
        setUser(response.data);
      },
      logout() {
        localStorage.removeItem(TOKEN_KEY);
        setToken(null);
        setUser(null);
      },
    }),
    [loading, token, user],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within AuthProvider");
  }
  return context;
}
