import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import type { ReactNode } from 'react';
import type { UsuarioResponseDTO } from '../dtos/usuario.dto';
import * as api from '../services/blogif.service';

interface AuthContextType {
  usuario: UsuarioResponseDTO | null;
  token: string | null;
  carregando: boolean;
  entrar: (email: string, senha: string) => Promise<void>;
  sair: () => Promise<void>;
  atualizarPerfil: (usuario: UsuarioResponseDTO) => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<UsuarioResponseDTO | null>(null);
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('blogif_token'));
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    if (token) {
      api.obterPerfilAtual()
        .then(setUsuario)
        .catch(() => {
          localStorage.removeItem('blogif_token');
          setToken(null);
          setUsuario(null);
        })
        .finally(() => setCarregando(false));
    } else {
      setCarregando(false);
    }
  }, [token]);

  const entrar = useCallback(async (email: string, senha: string) => {
    const response = await api.login({ email, senha });
    localStorage.setItem('blogif_token', response.token);
    setToken(response.token);
    setUsuario(response.usuario);
  }, []);

  const sair = useCallback(async () => {
    try {
      await api.logout();
    } finally {
      localStorage.removeItem('blogif_token');
      setToken(null);
      setUsuario(null);
    }
  }, []);

  const atualizarPerfil = useCallback((u: UsuarioResponseDTO) => {
    setUsuario(u);
  }, []);

  return (
    <AuthContext.Provider value={{ usuario, token, carregando, entrar, sair, atualizarPerfil }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextType {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth deve ser usado dentro de <AuthProvider>');
  }
  return ctx;
}
