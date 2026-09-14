/** Cabeçalho autenticado com contexto da empresa, usuário e logout. */
import { LogOut, Menu } from 'lucide-react';
import type { AuthenticatedUser } from '../../types/auth';
import { getInitials, roleLabel } from '../../types/auth';

interface HeaderProps {
  user: AuthenticatedUser;
  onOpenMenu: () => void;
  onLogout: () => void;
}

export function Header({ user, onOpenMenu, onLogout }: HeaderProps) {
  return (
    <header className="flex h-20 shrink-0 items-center justify-between border-b border-slate-200 bg-white px-5 sm:px-7">
      <div className="flex min-w-0 items-center gap-3 sm:gap-5">
        <button
          type="button"
          aria-label="Abrir menu"
          className="rounded-lg p-2 text-slate-600 transition hover:bg-slate-100 hover:text-maestro-navy lg:hidden"
          onClick={onOpenMenu}
        >
          <Menu size={22} aria-hidden="true" />
        </button>
        <div className="min-w-0">
          <p className="font-inter text-[11px] font-semibold tracking-[0.08em] text-slate-400">
            {user.company ? 'EMPRESA' : 'PLATAFORMA'}
          </p>
          <p className="truncate font-inter text-sm font-semibold text-maestro-navy sm:text-base">
            {user.company?.name ?? 'Administração global'}
          </p>
        </div>
      </div>

      <div className="flex items-center gap-2 sm:gap-4">
        <div className="hidden min-w-0 text-right sm:block">
          <p className="truncate font-inter text-sm font-semibold text-maestro-navy">{user.name}</p>
          <p className="font-inter text-xs text-slate-400">{roleLabel[user.role]}</p>
        </div>
        <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-maestro-navy font-inter text-sm font-semibold text-white" aria-label={`Perfil de ${user.name}`}>
          {getInitials(user.name)}
        </span>
        <button
          type="button"
          className="rounded-lg p-2 text-slate-500 transition hover:bg-slate-100 hover:text-maestro-orange focus:outline-none focus:ring-2 focus:ring-maestro-orange/30"
          onClick={onLogout}
          aria-label="Sair da conta"
          title="Sair"
        >
          <LogOut size={19} aria-hidden="true" />
        </button>
      </div>
    </header>
  );
}
