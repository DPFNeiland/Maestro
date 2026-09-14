/**
 * Estado global da sessão do usuário.
 *
 * // o zustand é p ver se o usuario está logado ou não, e se estiver logado, ele guarda o token de autenticação -> ou seja, não é p ver se está cadastrado, é aquele tempo em que vc reentra no site e ele entra direto pq o token foi salvo, mas caso tu queira reestrar de novo, ele vai pedir o login novamente, pq o token expira. Então é p ver se o usuário está logado ou não, e se estiver logado, ele guarda o token de autenticação.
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
