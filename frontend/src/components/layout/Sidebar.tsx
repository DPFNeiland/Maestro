/** Menu lateral responsivo com navegação desktop e drawer modal no mobile. */
import { X } from 'lucide-react';
import { NavLink } from 'react-router-dom';
import { useModalFocus } from '../../hooks/useModalFocus';
import type { NavigationItem } from './navigation';

interface SidebarProps {
  items: NavigationItem[];
  isMobileOpen: boolean;
  onClose: () => void;
  sectionTitle?: string;
  sectionDescription?: string;
}

interface SidebarContentProps extends Pick<SidebarProps, 'items' | 'onClose' | 'sectionTitle' | 'sectionDescription'> {
  showClose: boolean;
}

function SidebarContent({ items, onClose, sectionTitle, sectionDescription, showClose }: SidebarContentProps) {
  return (
    <>
      <div className="flex h-20 shrink-0 items-center justify-between border-b border-white/10 px-7">
        <span className="font-poppins text-[26px] font-semibold tracking-[-0.05em]">
          Maestro<span className="text-maestro-orange">.</span>
        </span>
        {showClose && (
          <button type="button" aria-label="Fechar menu" className="rounded-md p-2 text-white/70 transition hover:bg-white/10 hover:text-white" onClick={onClose}>
            <X size={20} aria-hidden="true" />
          </button>
        )}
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
            if (item.disabled || !item.to) {
              return <li key={item.label}><span title="Disponível em uma próxima etapa" aria-disabled="true" className={`${itemClassName} cursor-not-allowed text-white/42`}><Icon size={20} strokeWidth={1.8} aria-hidden="true" />{item.label}</span></li>;
            }
            return (
              <li key={item.label}>
                <NavLink to={item.to} onClick={onClose} className={({ isActive }) => `${itemClassName} ${isActive ? 'border-l-4 border-maestro-orange bg-white/[0.08] pl-3 text-white' : 'text-white/62 hover:bg-white/[0.06] hover:text-white'}`}>
                  {({ isActive }) => <><Icon className={isActive ? 'text-maestro-orange' : ''} size={20} strokeWidth={1.8} aria-hidden="true" />{item.label}</>}
                </NavLink>
              </li>
            );
          })}
        </ul>
      </nav>
    </>
  );
}

function MobileSidebar({ items, onClose, sectionTitle, sectionDescription }: Omit<SidebarProps, 'isMobileOpen'>) {
  const dialogRef = useModalFocus(onClose);
  return (
    <div className="fixed inset-0 z-40 lg:hidden">
      <button type="button" aria-label="Fechar menu" className="absolute inset-0 bg-maestro-navy/45" onClick={onClose} />
      <aside ref={dialogRef} role="dialog" aria-modal="true" aria-label="Menu principal" tabIndex={-1} className="absolute inset-y-0 left-0 flex w-72 max-w-[calc(100vw-2rem)] flex-col bg-maestro-navy text-white shadow-2xl">
        <SidebarContent items={items} onClose={onClose} sectionTitle={sectionTitle} sectionDescription={sectionDescription} showClose />
      </aside>
    </div>
  );
}

export function Sidebar({ items, isMobileOpen, onClose, sectionTitle, sectionDescription }: SidebarProps) {
  return (
    <>
      {isMobileOpen && <MobileSidebar items={items} onClose={onClose} sectionTitle={sectionTitle} sectionDescription={sectionDescription} />}
      <aside className="hidden w-72 shrink-0 flex-col bg-maestro-navy text-white lg:flex">
        <SidebarContent items={items} onClose={onClose} sectionTitle={sectionTitle} sectionDescription={sectionDescription} showClose={false} />
      </aside>
    </>
  );
}
