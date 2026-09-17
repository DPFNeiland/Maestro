import { apiRequest } from './api';

export type BackendProfile = 'PLATFORM_ADMIN' | 'TENANT_ADMIN' | 'MANAGER' | 'COLLABORATOR' | 'TENANT_USER';

export interface MyProfile {
  id: string;
  nomeCompleto: string;
  nomePreferencia: string | null;
  avatarDataUrl: string | null;
  email: string;
  empresaId: string | null;
  empresaNome: string | null;
  departamentoId: string | null;
  departamentoNome: string | null;
  cargo: string | null;
  senioridade: string | null;
  dataContratacao: string | null;
  centroCusto: string | null;
  gerenteNome: string | null;
  perfil: BackendProfile;
  ativo: boolean;
  ultimoAcesso: string | null;
}

export function profileDisplayName(profile: MyProfile) {
  return profile.nomePreferencia?.trim() || profile.nomeCompleto;
}

export function getMyProfile(signal?: AbortSignal) {
  return apiRequest<MyProfile>('/api/v1/me', { signal });
}

export function updateMyPresentation(nomePreferencia: string, avatarDataUrl: string | null) {
  return apiRequest<MyProfile>('/api/v1/me/apresentacao', {
    method: 'PATCH',
    body: JSON.stringify({ nomePreferencia: nomePreferencia.trim() || null, avatarDataUrl }),
  });
}

export function changeMyPassword(senhaAtual: string, novaSenha: string) {
  return apiRequest<void>('/api/v1/me/senha', {
    method: 'PATCH',
    body: JSON.stringify({ senhaAtual, novaSenha }),
  });
}
