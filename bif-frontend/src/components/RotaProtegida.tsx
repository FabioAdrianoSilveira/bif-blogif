import { Navigate } from 'react-router-dom';
import type { ReactNode } from 'react';
import { useAuth } from '../contexts/AuthContext';

interface RotaProtegidaProps {
  children: ReactNode;
  adminOnly?: boolean;
}

export function RotaProtegida({ children, adminOnly = false }: RotaProtegidaProps) {
  const { usuario, carregando } = useAuth();

  if (carregando) {
    return <div className="loading">Carregando...</div>;
  }

  if (!usuario) {
    return <Navigate to="/entrar" replace />;
  }

  if (adminOnly && !usuario.ehAdmin) {
    return <Navigate to="/" replace />;
  }

  return <>{children}</>;
}
