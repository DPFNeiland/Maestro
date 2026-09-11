import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { useAuthStore } from '../store/authStore';
import { apiRequest } from './api';

describe('apiRequest', () => {
  const fetchMock = vi.fn();

  beforeEach(() => {
    fetchMock.mockReset();
    vi.stubGlobal('fetch', fetchMock);
    useAuthStore.setState({ token: null, sessionExpired: false });
  });

  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('envia os cabeçalhos JSON e o token da sessão', async () => {
    useAuthStore.getState().setToken('token-teste');
    fetchMock.mockResolvedValue(new Response(JSON.stringify({ ok: true }), { status: 200 }));

    await apiRequest('/api/teste');

    const [, options] = fetchMock.mock.calls[0] as [string, RequestInit];
    const headers = options.headers as Headers;
    expect(headers.get('Accept')).toBe('application/json');
    expect(headers.get('Authorization')).toBe('Bearer token-teste');
    expect(headers.has('Content-Type')).toBe(false);
  });

  it('usa o detail do ProblemDetail e encerra uma sessão expirada', async () => {
    useAuthStore.getState().setToken('token-expirado');
    fetchMock.mockResolvedValue(new Response(JSON.stringify({ detail: 'Sessão inválida.' }), {
      status: 401,
      headers: { 'Content-Type': 'application/problem+json' },
    }));

    await expect(apiRequest('/api/protegido')).rejects.toMatchObject({
      message: 'Sessão inválida.',
      status: 401,
    });
    expect(useAuthStore.getState()).toMatchObject({ token: null, sessionExpired: true });
  });

  it('preserva o cancelamento para o chamador', async () => {
    const abortError = new DOMException('Cancelada', 'AbortError');
    fetchMock.mockRejectedValue(abortError);

    await expect(apiRequest('/api/teste')).rejects.toBe(abortError);
  });
});
