/** Área inicial do gestor; receberá indicadores e dados da equipe. */
import { AppShell } from '../../components/layout/AppShell';
import { useAuthStore } from '../../store/authStore';

export function ManagerDashboard() {
  const user = useAuthStore((state) => state.user);

  if (!user) return null;

  return <AppShell user={user}><div className="min-h-full" /></AppShell>;
}
