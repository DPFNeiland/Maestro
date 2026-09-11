import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { useAuthStore } from '../store/authStore';
import { apiRequest } from './api';

describe('apiRequest', () => {
  const fetchMock = vi.fn();

  beforeEach(() => {
    fetchMock.mockReset();
    vi.stubGlobal('fetch', fetchMock);
    useAuthStore.setState({ token: null });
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

  it('não envia o token da sessão em uma chamada pública', async () => {
    useAuthStore.getState().setToken('token-antigo');
    fetchMock.mockResolvedValue(new Response(JSON.stringify({ ok: true }), { status: 200 }));

    await apiRequest('/api/login', { authenticated: false });

    const [, options] = fetchMock.mock.calls[0] as [string, RequestInit];
    const headers = options.headers as Headers;
    expect(headers.has('Authorization')).toBe(false);
    expect(options).not.toHaveProperty('authenticated');
  });

  it('configura JSON somente quando o corpo contém JSON', async () => {
    fetchMock.mockResolvedValue(new Response(JSON.stringify({ ok: true }), { status: 200 }));

    await apiRequest('/api/teste', {
      method: 'POST',
      body: JSON.stringify({ nome: 'teste' }),
    });

    const [, options] = fetchMock.mock.calls[0] as [string, RequestInit];
    expect((options.headers as Headers).get('Content-Type')).toBe('application/json');
  });

  it('não força JSON para outros tipos de corpo', async () => {
    fetchMock.mockResolvedValue(new Response(JSON.stringify({ ok: true }), { status: 200 }));

    await apiRequest('/api/teste', { method: 'POST', body: new FormData() });

    const [, options] = fetchMock.mock.calls[0] as [string, RequestInit];
    expect((options.headers as Headers).has('Content-Type')).toBe(false);
  });

  it('preserva texto e um Content-Type informado pelo chamador', async () => {
    fetchMock.mockResolvedValue(new Response(JSON.stringify({ ok: true }), { status: 200 }));

    await apiRequest('/api/teste', {
      method: 'POST',
      body: 'conteúdo textual',
      headers: { 'Content-Type': 'text/plain; charset=utf-8' },
    });

    const [, options] = fetchMock.mock.calls[0] as [string, RequestInit];
    expect((options.headers as Headers).get('Content-Type')).toBe('text/plain; charset=utf-8');
  });

  it('usa o detail retornado em um ProblemDetail', async () => {
    fetchMock.mockResolvedValue(new Response(JSON.stringify({ detail: 'Sessão inválida.' }), {
      status: 401,
      headers: { 'Content-Type': 'application/problem+json' },
    }));

    await expect(apiRequest('/api/protegido')).rejects.toMatchObject({
      message: 'Sessão inválida.',
      status: 401,
    });
  });

  it('transforma falhas de conexão em erro controlado', async () => {
    fetchMock.mockRejectedValue(new TypeError('Failed to fetch'));

    await expect(apiRequest('/api/teste')).rejects.toMatchObject({
      message: 'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.',
      status: 0,
    });
  });

  it.each([204, 205])('retorna null para a resposta sem conteúdo %s', async (status) => {
    fetchMock.mockResolvedValue(new Response(null, { status }));

    await expect(apiRequest('/api/teste')).resolves.toBeNull();
  });

  it('rejeita uma resposta de sucesso que não contém JSON válido', async () => {
    fetchMock.mockResolvedValue(new Response('resposta inválida', { status: 200 }));

    await expect(apiRequest('/api/teste')).rejects.toMatchObject({
      message: 'A resposta do servidor não contém JSON válido.',
      status: 200,
    });
  });

  it('preserva o cancelamento para o chamador', async () => {
    const abortError = new DOMException('Cancelada', 'AbortError');
    fetchMock.mockRejectedValue(abortError);

    await expect(apiRequest('/api/teste')).rejects.toBe(abortError);
  });
});
