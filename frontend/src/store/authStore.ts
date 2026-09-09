import { create } from 'zustand';
import type { AuthenticatedUser } from '../types/auth';

interface AuthState {
  token: string | null;
  user: AuthenticatedUser | null;
  setSession: (token: string, user: AuthenticatedUser) => void;
  logout: () => void;
}

/**
 * Estado efêmero de sessão. A persistência (cookie seguro/refresh token) será
 * definida junto do contrato de autenticação do backend.
 */
export const useAuthStore = create<AuthState>((set) => ({
  token: null,
  user: null,
  setSession: (token, user) => set({ token, user }),
  logout: () => set({ token: null, user: null }),
}));
