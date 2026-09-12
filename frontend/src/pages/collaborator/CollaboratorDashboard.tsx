/** Área inicial do colaborador; receberá dados pessoais e de evolução. */
import { AppShell } from '../../components/layout/AppShell';
import { useAuthStore } from '../../store/authStore';

export function CollaboratorDashboard() {
  const user = useAuthStore((state) => state.user);

  if (!user) return null;

  return <AppShell user={user}><div className="min-h-full" /></AppShell>;
}
