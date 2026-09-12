/**
 * Estado global da sessão do usuário.
 *
 * O store evita passar `token` e `user` manualmente por vários componentes.
 * Neste momento ele é apenas memória da aplicação: recarregar a página limpa
 * os dados até que uma estratégia de persistência seja definida.
 */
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
  // Salva token e usuário juntos para que a sessão nunca fique parcialmente
  // preenchida após um login.
  setSession: (token, user) => set({ token, user }),
  // Limpa toda a sessão em uma única atualização.
  logout: () => set({ token: null, user: null }),
}));
