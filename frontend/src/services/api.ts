/**
 * Cliente HTTP compartilhado pela aplicação.
 *
 * Os serviços específicos, como `auth.ts`, chamam `apiRequest` em vez de
 * repetir `fetch`, headers e tratamento de erros em cada arquivo.
 */
import { useAuthStore } from '../store/authStore';

const apiBaseUrl = import.meta.env.VITE_API_URL ?? '';

export class ApiError extends Error {
  constructor(
    message: string,
    public readonly status: number,
    public readonly details?: unknown,
  ) {
    super(message);
    this.name = 'ApiError';
  }
}

function getErrorMessage(status: number, payload: unknown) {
  // Primeiro aproveitamos uma mensagem enviada pelo backend. Se ela não
  // existir, usamos uma mensagem padrão baseada no status HTTP.
  if (
    payload &&
    typeof payload === 'object' &&
    'message' in payload &&
    typeof payload.message === 'string'
  ) {
    return payload.message;
  }

  switch (status) {
    case 400:
      return 'Os dados informados são inválidos.';
    case 401:
      return 'Sua sessão expirou ou as credenciais são inválidas.';
    case 403:
      return 'Você não tem permissão para realizar esta ação.';
    case 404:
      return 'Recurso não encontrado.';
    case 409:
      return 'Existe um conflito com os dados informados.';
    case 422:
      return 'Não foi possível processar os dados informados.';
    case 500:
    case 503:
      return 'O servidor está indisponível. Tente novamente mais tarde.';
    default:
      return 'Não foi possível concluir a requisição.';
  }
}

export async function apiRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  // O tipo genérico T permite que cada chamada declare o formato esperado da
  // resposta, mantendo a função HTTP reutilizável.
  const token = useAuthStore.getState().token;
  const headers = new Headers(options.headers);

  if (!headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  if (token && !headers.has('Authorization')) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  let response: Response;

  try {
    response = await fetch(`${apiBaseUrl}${path}`, {
      ...options,
      headers,
    });
  } catch (caughtError) {
    // AbortError é intencional em buscas canceláveis e deve continuar sendo
    // tratado pelo componente que iniciou a requisição.
    if (caughtError instanceof DOMException && caughtError.name === 'AbortError') {
      throw caughtError;
    }

    throw new ApiError(
      'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.',
      0,
      caughtError,
    );
  }

  const payload = await response.json().catch(() => null);

  if (!response.ok) {
    // Centralizar esta conversão faz todos os serviços tratarem erros da mesma
    // maneira e permite ao componente consultar o status em `ApiError`.
    throw new ApiError(getErrorMessage(response.status, payload), response.status, payload);
  }

  return payload as T;
}
