export type UserRole = 'ADMIN' | 'MANAGER' | 'COLLABORATOR';

export interface AuthenticatedUser {
  id: string;
  name: string;
  role: UserRole;
  company: {
    id: string;
    name: string;
  };
}

export const roleLabel: Record<UserRole, string> = {
  ADMIN: 'Administrador',
  MANAGER: 'Gestor',
  COLLABORATOR: 'Colaborador',
};

export const dashboardPathByRole: Record<UserRole, string> = {
  ADMIN: '/admin/dashboard',
  MANAGER: '/gestor/dashboard',
  COLLABORATOR: '/colaborador/dashboard',
};

export function getInitials(name: string) {
  return name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0])
    .join('')
    .toUpperCase();
}
