import { create } from 'zustand';
// o zustand é p ver se o usuario está logado ou não, e se estiver logado, ele guarda o token de autenticação -> ou seja, não é p ver se está cadastrado, é aquele tempo em que vc reentra no site e ele entra direto pq o token foi salvo, mas caso tu queira reestrar de novo, ele vai pedir o login novamente, pq o token expira. Então é p ver se o usuário está logado ou não, e se estiver logado, ele guarda o token de autenticação.

interface AuthState {
  token: string | null;
  sessionExpired: boolean;
  setToken: (token: string) => void;
  logout: () => void;
  expireSession: () => void;
  clearSessionExpired: () => void;
}

/**
 * Estado efêmero de sessão. A persistência (cookie seguro/refresh token) será
 * definida junto do contrato de autenticação do backend.
 */
export const useAuthStore = create<AuthState>((set) => ({
  token: null,
  sessionExpired: false,
  setToken: (token) => set({ token, sessionExpired: false }),
  logout: () => set({ token: null, sessionExpired: false }),
  expireSession: () => set({ token: null, sessionExpired: true }),
  clearSessionExpired: () => set({ sessionExpired: false }),
}));
