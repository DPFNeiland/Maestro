import { AppShell } from '../../components/layout/AppShell';
import { useAuthStore } from '../../store/authStore';

/** The manager dashboard content will be composed here in the next delivery. */
export function ManagerDashboard() {
  const user = useAuthStore((state) => state.user);

  if (!user) return null;

  return <AppShell user={user}><div className="min-h-full" /></AppShell>;
}
