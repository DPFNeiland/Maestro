import { apiRequest, ApiError } from './api';

export interface ConsumoIa {
  id: string;
  ocorridoEm: string;
  colaboradorId: string;
  empresaId: string;
  departamentoId: string;
  ferramentaId: string;
  modeloId: string;
  aplicacao: string;
  quantidadeRequisicoes: number;
  tokensEntrada: number;
  tokensSaida: number;
  latenciaMs: number | null;
  status: 'success' | 'error' | 'rate_limited' | 'timeout';
  projetoId: string | null;
  centroCusto: string | null;
}

export interface PaginaConsumosIa {
  itens: ConsumoIa[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface ConsultaConsumosIa {
  empresaId: string;
  inicio: string;
  fim: string;
  pagina?: number;
  tamanho?: number;
}

const statusesConsumo = new Set<ConsumoIa['status']>([
  'success',
  'error',
  'rate_limited',
  'timeout',
]);

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

function isNullableString(value: unknown): value is string | null {
  return value === null || typeof value === 'string';
}

function isSafeNonNegativeInteger(value: unknown): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= 0;
}

function isDataHoraContrato(value: unknown): value is string {
  return typeof value === 'string'
    && /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$/.test(value)
    && Number.isFinite(dataHoraComparavel(value));
}

function isConsumoIa(value: unknown): value is ConsumoIa {
  if (!isRecord(value)) return false;

  return typeof value.id === 'string'
    && isDataHoraContrato(value.ocorridoEm)
    && typeof value.colaboradorId === 'string'
    && typeof value.empresaId === 'string'
    && typeof value.departamentoId === 'string'
    && typeof value.ferramentaId === 'string'
    && typeof value.modeloId === 'string'
    && typeof value.aplicacao === 'string'
    && isSafeNonNegativeInteger(value.quantidadeRequisicoes)
    && isSafeNonNegativeInteger(value.tokensEntrada)
    && isSafeNonNegativeInteger(value.tokensSaida)
    && (value.latenciaMs === null
      || (typeof value.latenciaMs === 'number' && Number.isFinite(value.latenciaMs) && value.latenciaMs >= 0))
    && typeof value.status === 'string'
    && statusesConsumo.has(value.status as ConsumoIa['status'])
    && isNullableString(value.projetoId)
    && isNullableString(value.centroCusto);
}

function isPaginaConsumosIa(value: unknown): value is PaginaConsumosIa {
  if (!isRecord(value) || !Array.isArray(value.itens)) return false;

  if (!isSafeNonNegativeInteger(value.pagina)
    || !isSafeNonNegativeInteger(value.tamanho)
    || value.tamanho < 1
    || value.tamanho > 100
    || !isSafeNonNegativeInteger(value.totalElementos)
    || !isSafeNonNegativeInteger(value.totalPaginas)) {
    return false;
  }

  const totalPaginasEsperado = value.totalElementos === 0
    ? 0
    : Math.ceil(value.totalElementos / value.tamanho);

  return value.itens.every(isConsumoIa)
    && value.itens.length <= value.tamanho
    && value.totalPaginas === totalPaginasEsperado;
}

export function normalizarDataHora(valor: string) {
  return valor.length === 16 ? `${valor}:00` : valor;
}

function dataHoraComparavel(valor: string) {
  const match = /^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})(?::(\d{2}))?$/.exec(valor);
  if (!match) return Number.NaN;

  const [, ano, mes, dia, hora, minuto, segundo = '0'] = match;
  const partes = [ano, mes, dia, hora, minuto, segundo].map(Number);
  const [anoNumero, mesNumero, diaNumero, horaNumero, minutoNumero, segundoNumero] = partes;
  const data = new Date(0);
  data.setUTCFullYear(anoNumero, mesNumero - 1, diaNumero);
  data.setUTCHours(horaNumero, minutoNumero, segundoNumero, 0);

  const dataValida = data.getUTCFullYear() === anoNumero
    && data.getUTCMonth() === mesNumero - 1
    && data.getUTCDate() === diaNumero
    && data.getUTCHours() === horaNumero
    && data.getUTCMinutes() === minutoNumero
    && data.getUTCSeconds() === segundoNumero;

  return dataValida ? data.getTime() : Number.NaN;
}

export function validarPeriodoConsulta(inicio: string, fim: string) {
  const inicioComparavel = dataHoraComparavel(inicio);
  const fimComparavel = dataHoraComparavel(fim);

  if (!Number.isFinite(inicioComparavel) || !Number.isFinite(fimComparavel)) {
    return 'Informe datas válidas para o período.';
  }

  if (fimComparavel <= inicioComparavel) {
    return 'A data final deve ser posterior à data inicial.';
  }

  const limiteTrintaEUmDias = 31 * 24 * 60 * 60 * 1000;
  if (fimComparavel - inicioComparavel > limiteTrintaEUmDias) {
    return 'O período consultado não pode ultrapassar 31 dias.';
  }

  return null;
}

export async function consultarConsumosIa(filtros: ConsultaConsumosIa, signal?: AbortSignal) {
  if (!import.meta.env.DEV) {
    throw new ApiError(
      'A consulta de consumo só está disponível localmente até a implementação de JWT/RBAC.',
      0,
    );
  }

  const params = new URLSearchParams({
    empresaId: filtros.empresaId,
    inicio: filtros.inicio,
    fim: filtros.fim,
    pagina: String(filtros.pagina ?? 0),
    tamanho: String(filtros.tamanho ?? 20),
  });

  const payload = await apiRequest<unknown>(`/api/v1/consumos-ia?${params.toString()}`, {
    method: 'GET',
    signal,
  });

  if (!isPaginaConsumosIa(payload)) {
    throw new ApiError(
      'A API retornou dados de consumo em formato incompatível.',
      0,
      payload,
    );
  }

  return payload;
}
