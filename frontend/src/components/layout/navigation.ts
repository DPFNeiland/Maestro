/**
 * Configuração declarativa da navegação.
 * O mesmo Sidebar recebe listas diferentes conforme o papel do usuário.
 */
import type { LucideIcon } from 'lucide-react';
import {
  BarChart3,
  Bot,
  Building2,
  CreditCard,
  FileUp,
  Gauge,
  LayoutDashboard,
  Lightbulb,
  ShieldCheck,
  TriangleAlert,
  Trophy,
  UsersRound,
} from 'lucide-react';
import type { UserRole } from '../../types/auth';

export interface NavigationItem {
  label: string;
  icon: LucideIcon;
  to?: string;
  disabled?: boolean;
}

/**
 * Only dashboard routes are live at this stage. The remaining entries make
 * the information architecture explicit without creating empty pages.
 */
export const navigationByRole: Record<UserRole, NavigationItem[]> = {
  ADMIN: [
    { label: 'Visão geral', icon: LayoutDashboard, to: '/admin/dashboard' },
    { label: 'Usuários', icon: UsersRound, disabled: true },
    { label: 'Departamentos', icon: Building2, disabled: true },
    { label: 'Políticas', icon: ShieldCheck, disabled: true },
    { label: 'Importações', icon: FileUp, disabled: true },
  ],
  MANAGER: [
    { label: 'Painel do departamento', icon: LayoutDashboard, to: '/gestor/dashboard' },
    { label: 'Equipe e ranking', icon: UsersRound, disabled: true },
    { label: 'Custos e ROI', icon: BarChart3, disabled: true },
    { label: 'Riscos', icon: TriangleAlert, disabled: true },
    { label: 'Recomendações', icon: Lightbulb, disabled: true },
  ],
  COLLABORATOR: [
    { label: 'Meu painel', icon: LayoutDashboard, to: '/colaborador/dashboard' },
    { label: 'Gateway de IA', icon: Bot, disabled: true },
    { label: 'Meus AI Credits', icon: CreditCard, disabled: true },
    { label: 'Missões e capacitação', icon: Trophy, disabled: true },
    { label: 'Minha evolução', icon: Gauge, disabled: true },
  ],
};
