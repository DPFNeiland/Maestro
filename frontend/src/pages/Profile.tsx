import { AppShell } from '../components/layout/AppShell';
import { useAuthStore } from '../store/authStore';

export function Profile() {
  const user = useAuthStore((state) => state.user);

  if (!user) return null;

  return (
    <AppShell user={user}>
      <div className="mx-auto max-w-5xl">
        <p className="text-sm font-medium text-maestro-teal">Área autenticada</p>
        <h1 className="mt-2 font-poppins text-3xl font-semibold">Meu perfil</h1>
        <p className="mt-3 text-slate-600">Os dados do usuário e o logout serão integrados aqui.</p>
      </div>
    </AppShell>
  );
}