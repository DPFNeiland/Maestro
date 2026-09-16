/**
 * Camada de autenticação do frontend.
 *
 * Este arquivo reúne as chamadas relacionadas ao acesso do usuário:
 * - pesquisa de empresas disponíveis;
 * - pesquisa de perfis dentro da empresa escolhida;
 * - envio das credenciais para o login.
 *
 * A responsabilidade de fazer o HTTP fica em `api.ts`. Aqui ficam apenas os
 * contratos dos dados e os endpoints específicos da autenticação.
 */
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
}

export interface LoginResponse {
  token?: string;
  accessToken?: string;
  user?: AuthenticatedUser;
  message?: string;
}

interface AccessTokenClaims {
  sub?: unknown;
  name?: unknown;
  preferred_username?: unknown;
  company_id?: unknown;
  roles?: unknown;
  exp?: unknown;
}

function decodeJwtClaims(token: string): AccessTokenClaims {
  const encodedPayload = token.split('.')[1];
  if (!encodedPayload) throw new Error('O token de acesso retornado é inválido.');

  try {
    const base64 = encodedPayload.replace(/-/g, '+').replace(/_/g, '/')
      .padEnd(Math.ceil(encodedPayload.length / 4) * 4, '=');
    const bytes = atob(base64);
    const json = decodeURIComponent(
      Array.from(bytes, (character) => `%${character.charCodeAt(0).toString(16).padStart(2, '0')}`).join(''),
    );
    return JSON.parse(json) as AccessTokenClaims;
  } catch {
    throw new Error('O token de acesso retornado é inválido.');
  }
}

/** Converte as claims atuais do backend para o contexto de navegação da UI. */
export function userFromAccessToken(token: string): AuthenticatedUser {
  const claims = decodeJwtClaims(token);
  const roles = Array.isArray(claims.roles)
    ? claims.roles.filter((role): role is string => typeof role === 'string')
    : [];

  if (typeof claims.sub !== 'string' || !claims.sub.trim()) {
    throw new Error('O token de acesso não identifica o usuário.');
  }

  if (typeof claims.exp === 'number' && claims.exp * 1000 <= Date.now()) {
    throw new Error('O token de acesso retornado está expirado.');
  }

  const isPlatformAdmin = roles.includes('PLATFORM_ADMIN');
  const isTenantAdmin = roles.includes('TENANT_ADMIN');
  const isManager = roles.includes('MANAGER');
  const isCollaborator = roles.includes('COLLABORATOR') || roles.includes('TENANT_USER');
  if (!isPlatformAdmin && !isTenantAdmin && !isManager && !isCollaborator) {
    throw new Error('O perfil retornado pelo servidor ainda não é suportado.');
  }

  const companyId = typeof claims.company_id === 'string' ? claims.company_id.trim() : '';
  if (!isPlatformAdmin && !companyId) {
    throw new Error('O token de acesso não identifica a empresa do usuário.');
  }

  const claimName = typeof claims.name === 'string'
    ? claims.name.trim()
    : typeof claims.preferred_username === 'string'
      ? claims.preferred_username.trim()
      : '';

  return {
    id: claims.sub,
    name: claimName || (isPlatformAdmin ? 'Administrador global' : 'Usuário'),
    role: isPlatformAdmin || isTenantAdmin ? 'ADMIN' : isManager ? 'MANAGER' : 'COLLABORATOR',
    company: isPlatformAdmin ? null : { id: companyId, name: companyId },
  };
}

/**
 * Busca empresas que combinam com o texto digitado no formulário.
 *
 * `signal` vem de um `AbortController` usado pelo campo de busca. Quando o
 * usuário digita novamente, a pesquisa anterior pode ser cancelada para que
 * uma resposta antiga não substitua uma resposta mais recente.
 */
export function searchCompanies(query: string, signal?: AbortSignal) {
  const params = new URLSearchParams({ query });
  return apiRequest<AuthenticationOptionsResponse>(`/api/auth/companies?${params}`, {
    signal,
    authenticated: false,
  })
    .then((response) => response.items);
}

/**
 * Busca os perfis de acesso disponíveis dentro da empresa escolhida.
 *
 * A empresa é enviada no parâmetro `companyId` porque um mesmo perfil pode
 * existir em empresas diferentes. Assim, o backend retorna somente opções
 * válidas para o contexto selecionado.
 */
export function searchAccessProfiles(companyId: string, query: string, signal?: AbortSignal) {
  const params = new URLSearchParams({ companyId, query });
  return apiRequest<AuthenticationOptionsResponse>(`/api/auth/access-profiles?${params}`, {
    signal,
    authenticated: false,
  })
    .then((response) => response.items);
}

/** Envia as credenciais e o contexto de acesso para o endpoint de login. */
export function login(request: LoginRequest) {
  return apiRequest<LoginResponse>('/api/login', {
    method: 'POST',
    body: JSON.stringify(request),
    authenticated: false,
  });
}
