import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { setUnauthorizedHandler, tokenStore, TOKEN_KEY, USER_KEY } from "../api/client";
import { authApi } from "../api/services";
import type { AuthResponse, LoginRequest, RegisterRequest, Role, UserResponse } from "../types";

interface AuthState {
  user: UserResponse | null;
  role: Role | null;
  loading: boolean;
  login: (body: LoginRequest) => Promise<AuthResponse>;
  register: (body: RegisterRequest) => Promise<AuthResponse>;
  logout: () => void;
  refresh: () => Promise<void>;
}

const AuthContext = createContext<AuthState | undefined>(undefined);

function readCachedUser(): UserResponse | null {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as UserResponse;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(readCachedUser);
  const [loading, setLoading] = useState(Boolean(localStorage.getItem(TOKEN_KEY)));

  const logout = useCallback(() => {
    tokenStore.clear();
    setUser(null);
  }, []);

  const refresh = useCallback(async () => {
    if (!tokenStore.get()) {
      setUser(null);
      setLoading(false);
      return;
    }
    try {
      const me = await authApi.me();
      setUser(me);
      localStorage.setItem(USER_KEY, JSON.stringify(me));
    } catch {
      logout();
    } finally {
      setLoading(false);
    }
  }, [logout]);

  useEffect(() => {
    setUnauthorizedHandler(() => setUser(null));
    void refresh();
  }, [refresh]);

  const handleAuth = useCallback(async (res: AuthResponse) => {
    tokenStore.set(res.token);
    // /auth/me returns the full profile; the auth payload is only a summary.
    const me = await authApi.me().catch(
      () =>
        ({
          id: res.userId,
          name: res.name,
          email: res.email,
          role: res.role,
          createdAt: new Date().toISOString(),
        }) as UserResponse,
    );
    setUser(me);
    localStorage.setItem(USER_KEY, JSON.stringify(me));
    return res;
  }, []);

  const value = useMemo<AuthState>(
    () => ({
      user,
      role: user?.role ?? null,
      loading,
      login: async (body) => handleAuth(await authApi.login(body)),
      register: async (body) => handleAuth(await authApi.register(body)),
      logout,
      refresh,
    }),
    [user, loading, handleAuth, logout, refresh],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth must be used inside <AuthProvider>");
  return ctx;
}
