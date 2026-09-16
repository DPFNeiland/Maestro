/** Cabeçalho autenticado com contexto da empresa, usuário e logout. */
import { LogOut, Menu } from 'lucide-react';
import type { RefObject } from 'react';
import type { AuthenticatedUser } from '../../types/auth';
import { getInitials, roleLabel } from '../../types/auth';
import type { AdminNavigationSection, AdminNavigationSectionId } from './navigation';

interface HeaderProps {
  user: AuthenticatedUser;
  menuButtonRef?: RefObject<HTMLButtonElement | null>;
  onOpenMenu: () => void;
  onLogout: () => void;
  sectionTabs?: AdminNavigationSection[];
  activeSectionId?: AdminNavigationSectionId;
  onSectionChange?: (section: AdminNavigationSection) => void;
}

export function Header({
  user, menuButtonRef, onOpenMenu, onLogout, sectionTabs, activeSectionId, onSectionChange,
}: HeaderProps) {
  return (
    <header className="relative flex h-20 shrink-0 items-center justify-between border-b border-slate-200 bg-white px-5 sm:px-7">
      <div className="flex min-w-0 items-center gap-3 sm:gap-5">
        <button
          ref={menuButtonRef}
          type="button"
          aria-label="Abrir menu"
          className="rounded-lg p-2 text-slate-600 transition hover:bg-slate-100 hover:text-maestro-navy lg:hidden"
          onClick={onOpenMenu}
        >
          <Menu size={22} aria-hidden="true" />
        </button>
        <div className={`min-w-0 ${sectionTabs ? 'hidden lg:block' : ''}`}>
          <p className="font-inter text-[11px] font-semibold tracking-[0.08em] text-slate-400">
            {user.company ? 'EMPRESA' : 'PLATAFORMA'}
          </p>
          <p className="truncate font-inter text-sm font-semibold text-maestro-navy sm:text-base">
            {user.company?.name ?? 'Administração global'}
          </p>
        </div>
      </div>

      {sectionTabs && (
        <nav
          aria-label="Áreas do administrador"
          className="absolute left-1/2 flex -translate-x-1/2 items-center rounded-xl border border-slate-200 bg-slate-50 p-1"
        >
          {sectionTabs.map((section) => {
            const selected = section.id === activeSectionId;
            return (
              <button
                key={section.id}
                type="button"
                aria-current={selected ? 'page' : undefined}
                onClick={() => onSectionChange?.(section)}
                className={`rounded-lg px-3 py-2 font-inter text-xs font-semibold transition sm:px-5 sm:text-sm ${selected
                  ? 'bg-maestro-navy text-white shadow-sm'
                  : 'text-slate-500 hover:bg-white hover:text-maestro-navy'}`}
              >
                {section.label}
              </button>
            );
          })}
        </nav>
      )}

      <div className="flex items-center gap-2 sm:gap-4">
        <div className={`min-w-0 text-right ${sectionTabs ? 'hidden xl:block' : 'hidden sm:block'}`}>
          <p className="truncate font-inter text-sm font-semibold text-maestro-navy">{user.name}</p>
          <p className="font-inter text-xs text-slate-400">{roleLabel[user.role]}</p>
        </div>
        <span className={`h-10 w-10 shrink-0 items-center justify-center rounded-full bg-maestro-navy font-inter text-sm font-semibold text-white ${sectionTabs ? 'hidden sm:flex' : 'flex'}`} aria-label={`Perfil de ${user.name}`}>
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
