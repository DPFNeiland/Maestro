import { apiRequest } from './api';
import type { AuthenticatedUser } from '../types/auth';

/** Item mínimo retornado pelos catálogos de autenticação. */
export interface AuthenticationOption {
  id: string;
  name: string;
}

interface AuthenticationOptionsResponse {
  items: AuthenticationOption[];
}

export interface LoginRequest {
  email: string;
  password: string;
  companyId: string;
  roleId: string;
}

export interface LoginResponse {
  token?: string;
  accessToken?: string;
  user?: AuthenticatedUser;
  message?: string;
}

/**
 * Contrato para o catálogo público de empresas elegíveis ao login.
 * O endpoint deve aplicar limites, normalização e rate limiting no backend.
 */
export function searchCompanies(query: string, signal?: AbortSignal) {
  const params = new URLSearchParams({ query });
  return apiRequest<AuthenticationOptionsResponse>(`/api/auth/companies?${params}`, { signal })
    .then((response) => response.items);
}

/**
 * Os perfis são consultados no contexto da empresa selecionada. Isso impede
 * apresentar um perfil que não exista naquela organização.
 */
export function searchAccessProfiles(companyId: string, query: string, signal?: AbortSignal) {
  const params = new URLSearchParams({ companyId, query });
  return apiRequest<AuthenticationOptionsResponse>(`/api/auth/access-profiles?${params}`, { signal })
    .then((response) => response.items);
}

export function login(request: LoginRequest) {
  return apiRequest<LoginResponse>('/api/login', {
    method: 'POST',
    body: JSON.stringify(request),
  });
}
