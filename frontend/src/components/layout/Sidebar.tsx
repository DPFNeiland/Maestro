/**
 * Menu lateral reutilizável.
 * Em telas pequenas ele funciona como drawer; em telas grandes permanece
 * visível. Os itens vêm de `navigation.ts`, portanto este componente não
 * precisa conhecer as regras de cada papel.
 */
import { X } from 'lucide-react';
import { NavLink } from 'react-router-dom';
import type { NavigationItem } from './navigation';

interface SidebarProps {
  items: NavigationItem[];
  isMobileOpen: boolean;
  onClose: () => void;
  sectionTitle?: string;
  sectionDescription?: string;
}

export function Sidebar({ items, isMobileOpen, onClose, sectionTitle, sectionDescription }: SidebarProps) {
  return (
    <>
      {isMobileOpen && (
        <button
          type="button"
          aria-label="Fechar menu"
          className="fixed inset-0 z-30 bg-maestro-navy/45 lg:hidden"
          onClick={onClose}
        />
      )}
      <aside
        className={`fixed inset-y-0 left-0 z-40 flex w-72 flex-col bg-maestro-navy text-white shadow-2xl transition-transform duration-200 lg:relative lg:z-auto lg:translate-x-0 lg:shadow-none ${isMobileOpen ? 'translate-x-0' : '-translate-x-full'}`}
      >
        <div className="flex h-20 shrink-0 items-center justify-between border-b border-white/10 px-7">
          <span className="font-poppins text-[26px] font-semibold tracking-[-0.05em]">
            Maestro<span className="text-maestro-orange">.</span>
          </span>
          <button
            type="button"
            aria-label="Fechar menu"
            className="rounded-md p-2 text-white/70 transition hover:bg-white/10 hover:text-white lg:hidden"
            onClick={onClose}
          >
            <X size={20} aria-hidden="true" />
          </button>
        </div>

        <nav className="flex-1 overflow-y-auto px-4 py-5" aria-label="Navegação principal">
          {sectionTitle && (
            <div className="mb-5 px-4">
              <p className="font-poppins text-base font-semibold text-white">{sectionTitle}</p>
              <p className="mt-1 text-xs text-white/45">{sectionDescription}</p>
            </div>
          )}
          <ul className="space-y-1.5">
            {items.map((item) => {
              const Icon = item.icon;
              const itemClassName = 'flex min-h-12 w-full items-center gap-3 rounded-xl px-4 text-left font-inter text-sm font-semibold transition';

              // Itens futuros aparecem na arquitetura, mas não navegam para
              // páginas inexistentes enquanto ainda estão desabilitados.
              if (item.disabled || !item.to) {
                return (
                  <li key={item.label}>
                    <span
                      title="Disponível em uma próxima etapa"
                      aria-disabled="true"
                      className={`${itemClassName} cursor-not-allowed text-white/42`}
                    >
                      <Icon size={20} strokeWidth={1.8} aria-hidden="true" />
                      {item.label}
                    </span>
                  </li>
                );
              }

              return (
                <li key={item.label}>
                  <NavLink
                    to={item.to}
                    onClick={onClose}
                    className={({ isActive }) => `${itemClassName} ${isActive
                      ? 'border-l-4 border-maestro-orange bg-white/[0.08] pl-3 text-white'
                      : 'text-white/62 hover:bg-white/[0.06] hover:text-white'}`}
                  >
                    {({ isActive }) => (
                      <>
                        <Icon className={isActive ? 'text-maestro-orange' : ''} size={20} strokeWidth={1.8} aria-hidden="true" />
                        {item.label}
                      </>
                    )}
                  </NavLink>
                </li>
              );
            })}
          </ul>
        </nav>
      </aside>
    </>
  );
}
