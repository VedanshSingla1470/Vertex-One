import {
  createContext,
  useContext,
  useMemo,
  useState,
  type ReactNode
} from "react";
import { loginRequest } from "../services/authService";

interface AuthUser {
  email: string;
  authorities: string[];
}

interface AuthContextValue {
  token: string | null;
  user: AuthUser | null;
  isAuthenticated: boolean;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

function readTokenUser(token: string): AuthUser | null {
  try {
    const payload = token.split(".")[1];
    const normalized = payload.replace(/-/g, "+").replace(/_/g, "/");
    const claims = JSON.parse(atob(normalized));

    if (claims.exp && Date.now() >= claims.exp * 1000) {
      return null;
    }

    return {
      email: claims.sub ?? claims.email ?? "Authenticated user",
      authorities: Array.isArray(claims.authorities)
        ? claims.authorities
        : []
    };
  } catch {
    return null;
  }
}

function getInitialToken(): string | null {
  const savedToken = localStorage.getItem("vertex_access_token");

  if (!savedToken || !readTokenUser(savedToken)) {
    localStorage.removeItem("vertex_access_token");
    return null;
  }

  return savedToken;
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(getInitialToken);

  const user = useMemo(
    () => (token ? readTokenUser(token) : null),
    [token]
  );

  async function login(email: string, password: string) {
    const result = await loginRequest({ email, password });

    if (!result.accessToken) {
      throw new Error("The server did not return an access token.");
    }

    localStorage.setItem("vertex_access_token", result.accessToken);
    setToken(result.accessToken);
  }

  function logout() {
    localStorage.removeItem("vertex_access_token");
    setToken(null);
  }

  return (
    <AuthContext.Provider
      value={{
        token,
        user,
        isAuthenticated: Boolean(token && user),
        login,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);

  if (!context) {
    throw new Error("useAuth must be used inside AuthProvider");
  }

  return context;
}
