/**
 * Serviços responsáveis por solicitar os dados dos dashboards.
 *
 * Cada função representa o endpoint de um papel. O tipo da resposta é
 * genérico porque os contratos detalhados de cada dashboard ainda serão
 * definidos pelo backend.
 */
import { apiRequest } from './api';

/** Common filters accepted by the future dashboard endpoints. */
export interface DashboardFilters {
  from?: string;
  to?: string;
}

function queryString(filters?: DashboardFilters) {
  // URLSearchParams codifica corretamente os parâmetros e evita montar a URL
  // manualmente com concatenações frágeis.
  const params = new URLSearchParams();
  if (filters?.from) params.set('from', filters.from);
  if (filters?.to) params.set('to', filters.to);

  const query = params.toString();
  return query ? `?${query}` : '';
}

/**
 * Each dashboard will declare its response type when its real API contract is
 * agreed. The server derives company and authorization scope from the JWT.
 */
export function getAdminDashboard<T>(filters?: DashboardFilters) {
  return apiRequest<T>(`/api/dashboards/admin${queryString(filters)}`);
}

export function getManagerDashboard<T>(filters?: DashboardFilters) {
  return apiRequest<T>(`/api/dashboards/manager${queryString(filters)}`);
}

export function getCollaboratorDashboard<T>(filters?: DashboardFilters) {
  return apiRequest<T>(`/api/dashboards/collaborator${queryString(filters)}`);
}
