/**
 * Moldura comum das telas autenticadas.
 * Dashboard e perfil fornecem apenas seu conteúdo; este componente fornece
 * menu lateral, cabeçalho, área rolável e comportamento de logout.
 */
import { type PropsWithChildren, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuthStore } from '../../store/authStore';
import type { AuthenticatedUser } from '../../types/auth';
import { Header } from './Header';
import { navigationByRole } from './navigation';
import { Sidebar } from './Sidebar';

interface AppShellProps extends PropsWithChildren {
  user: AuthenticatedUser;
}

/** Shared post-login layout. Dashboard pages provide only their own content. */
export function AppShell({ children, user }: AppShellProps) {
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);
  const logout = useAuthStore((state) => state.logout);
  const navigate = useNavigate();

  function handleLogout() {
    // Primeiro removemos a sessão; depois trocamos a URL para impedir que a
    // tela protegida continue visível após o logout.
    logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="flex h-screen w-full overflow-hidden bg-[#F8FAFC]">
      <Sidebar
        items={navigationByRole[user.role]}
        isMobileOpen={isMobileMenuOpen}
        onClose={() => setIsMobileMenuOpen(false)}
      />
      <div className="flex min-w-0 flex-1 flex-col">
        <Header
          user={user}
          onOpenMenu={() => setIsMobileMenuOpen(true)}
          onLogout={handleLogout}
        />
        <main className="flex-1 overflow-y-auto bg-[#F8FAFC] p-5 sm:p-7 lg:p-8">{children}</main>
      </div>
    </div>
  );
}
