import { fireEvent, render, screen } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import * as apiModule from '../../services/api';
import { useAuthStore } from '../../store/authStore';
import { LoginForm } from './LoginForm';

function renderLogin() {
  render(
    <MemoryRouter initialEntries={['/login']}>
      <Routes>
        <Route path="/login" element={<LoginForm />} />
        <Route path="/dashboard" element={<h1>Dashboard de teste</h1>} />
      </Routes>
    </MemoryRouter>,
  );
}

function preencherEEnviarLogin() {
  fireEvent.change(screen.getByLabelText('E-mail corporativo'), {
    target: { value: 'pessoa@empresa.com' },
  });
  fireEvent.change(screen.getByLabelText('Senha'), {
    target: { value: 'senha-segura' },
  });
  fireEvent.click(screen.getByRole('button', { name: 'Entrar' }));
}

describe('LoginForm', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    useAuthStore.setState({ token: null });
  });

  it.each([
    ['token', { token: ' token-teste ' }],
    ['accessToken', { accessToken: ' token-teste ' }],
  ])('navega para o Dashboard após receber %s', async (_campo, payload) => {
    const request = vi.spyOn(apiModule, 'apiRequest').mockResolvedValue(payload);

    renderLogin();
    preencherEEnviarLogin();

    expect(await screen.findByRole('heading', { name: 'Dashboard de teste' })).toBeInTheDocument();
    expect(useAuthStore.getState().token).toBe('token-teste');
    expect(request).toHaveBeenCalledWith('/api/login', expect.objectContaining({
      authenticated: false,
    }));
  });

  it.each([
    null,
    'token-fora-de-objeto',
    123,
    { token: '   ' },
    { token: 123 },
  ])('rejeita uma resposta sem token válido', async (payload) => {
    vi.spyOn(apiModule, 'apiRequest').mockResolvedValue(payload);

    renderLogin();
    preencherEEnviarLogin();

    expect(await screen.findByRole('alert')).toHaveTextContent(
      'A resposta de autenticação não contém um token de acesso.',
    );
    expect(useAuthStore.getState().token).toBeNull();
  });
});
