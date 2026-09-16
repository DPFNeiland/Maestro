import { fireEvent, render, screen, within } from '@testing-library/react';
import { LayoutDashboard } from 'lucide-react';
import { useRef, useState } from 'react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { Sidebar } from './Sidebar';

function SidebarHarness() {
  const [open, setOpen] = useState(false);
  const triggerRef = useRef<HTMLButtonElement>(null);
  return (
    <MemoryRouter>
      <button ref={triggerRef} type="button" onClick={() => setOpen(true)}>Abrir navegação</button>
      <Sidebar
        items={[{ label: 'Visão geral', icon: LayoutDashboard, to: '/admin/dashboard' }]}
        isMobileOpen={open}
        onClose={() => setOpen(false)}
      />
    </MemoryRouter>
  );
}

describe('Sidebar mobile', () => {
  it('remove o drawer fechado da árvore e restaura o foco ao fechar com Escape', () => {
    render(<SidebarHarness />);
    const trigger = screen.getByRole('button', { name: 'Abrir navegação' });

    expect(screen.queryByRole('dialog', { name: 'Menu principal' })).not.toBeInTheDocument();
    trigger.focus();
    fireEvent.click(trigger);

    const dialog = screen.getByRole('dialog', { name: 'Menu principal' });
    expect(dialog).toBeInTheDocument();
    expect(within(dialog).getByRole('button', { name: 'Fechar menu' })).toHaveFocus();

    fireEvent.keyDown(document, { key: 'Escape' });

    expect(screen.queryByRole('dialog', { name: 'Menu principal' })).not.toBeInTheDocument();
    expect(trigger).toHaveFocus();
  });
});
