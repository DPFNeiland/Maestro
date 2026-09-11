import { fireEvent, render, screen } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import * as apiModule from '../../services/api';
import { useAuthStore } from '../../store/authStore';
import { LoginForm } from './LoginForm';

describe('LoginForm', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    useAuthStore.setState({ token: null });
  });

  it('navega para o Dashboard após receber um token', async () => {
    vi.spyOn(apiModule, 'apiRequest').mockResolvedValue({ token: 'token-teste' });

    render(
      <MemoryRouter initialEntries={['/login']}>
        <Routes>
          <Route path="/login" element={<LoginForm />} />
          <Route path="/dashboard" element={<h1>Dashboard de teste</h1>} />
        </Routes>
      </MemoryRouter>,
    );

    fireEvent.change(screen.getByLabelText('E-mail corporativo'), {
      target: { value: 'pessoa@empresa.com' },
    });
    fireEvent.change(screen.getByLabelText('Senha'), {
      target: { value: 'senha-segura' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Entrar' }));

    expect(await screen.findByRole('heading', { name: 'Dashboard de teste' })).toBeInTheDocument();
    expect(useAuthStore.getState().token).toBe('token-teste');
  });
});
