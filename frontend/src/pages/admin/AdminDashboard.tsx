/** Área inicial do administrador; o conteúdo analítico será adicionado aqui. */
import { AppShell } from '../../components/layout/AppShell';
import { useAuthStore } from '../../store/authStore';

export function AdminDashboard() {
  const user = useAuthStore((state) => state.user);

  if (!user) return null;

  return <AppShell user={user}><div className="min-h-full" /></AppShell>;
}
