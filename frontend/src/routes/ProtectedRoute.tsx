/** Protege páginas que exigem apenas uma sessão autenticada. */
import type { PropsWithChildren } from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';

export function ProtectedRoute({ children }: PropsWithChildren) {
  const token = useAuthStore((state) => state.token);
  const location = useLocation();

  if (!token) {
    // `state.from` preserva a URL original para permitir um redirecionamento
    // posterior, caso o fluxo de login decida usá-la.
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  return children;
}