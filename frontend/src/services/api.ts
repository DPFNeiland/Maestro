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
  if (payload && typeof payload === 'object') {
    if ('detail' in payload && typeof payload.detail === 'string') {
      return payload.detail;
    }

    if ('message' in payload && typeof payload.message === 'string') {
      return payload.message;
    }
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

function isJsonBody(body: BodyInit | null | undefined) {
  if (typeof body !== 'string') return false;

  try {
    JSON.parse(body);
    return true;
  } catch {
    return false;
  }
}

export async function apiRequest<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = useAuthStore.getState().token;
  const headers = new Headers(options.headers);

  if (!headers.has('Accept')) {
    headers.set('Accept', 'application/json');
  }

  if (isJsonBody(options.body) && !headers.has('Content-Type')) {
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
    if (caughtError instanceof DOMException && caughtError.name === 'AbortError') {
      throw caughtError;
    }

    throw new ApiError(
      'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.',
      0,
      caughtError,
    );
  }

  const payload = response.status === 204 ? null : await response.json().catch(() => null);

  if (!response.ok) {
    throw new ApiError(getErrorMessage(response.status, payload), response.status, payload);
  }

  return payload as T;
}
