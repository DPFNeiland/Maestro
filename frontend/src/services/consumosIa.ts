import { isLosslessNumber, parse } from 'lossless-json';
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
  tokensEntrada: bigint;
  tokensSaida: bigint;
  latenciaMs: number | null;
  status: 'success' | 'error' | 'rate_limited' | 'timeout';
  projetoId: string | null;
  centroCusto: string | null;
}

export interface PaginaConsumosIa {
  itens: ConsumoIa[];
  pagina: number;
  tamanho: number;
  totalElementos: bigint;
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

const camposLong = new Set(['tokensEntrada', 'tokensSaida', 'totalElementos']);
const longMaximo = 9_223_372_036_854_775_807n;
const inteiroMaximo = 2_147_483_647;

async function parseConsumosResponse(response: Response) {
  return parse(await response.text(), (key, value) => {
    if (!isLosslessNumber(value)) return value;

    const numeroComoTexto = value.toString();
    if (camposLong.has(key) && /^-?(?:0|[1-9]\d*)$/.test(numeroComoTexto)) {
      return BigInt(numeroComoTexto);
    }

    return Number(numeroComoTexto);
  });
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}

function hasValidUnicode(value: string) {
  if (value.includes('\0')) return false;

  for (let index = 0; index < value.length; index += 1) {
    const codeUnit = value.charCodeAt(index);

    if (codeUnit >= 0xD800 && codeUnit <= 0xDBFF) {
      if (index + 1 >= value.length) return false;
      const nextCodeUnit = value.charCodeAt(index + 1);
      if (nextCodeUnit < 0xDC00 || nextCodeUnit > 0xDFFF) return false;
      index += 1;
    } else if (codeUnit >= 0xDC00 && codeUnit <= 0xDFFF) {
      return false;
    }
  }

  return true;
}

function isRequiredString(value: unknown, maximumLength: number): value is string {
  return typeof value === 'string'
    && value.length > 0
    && value.length <= maximumLength
    && value === value.trim()
    && hasValidUnicode(value);
}

function isOptionalString(value: unknown, maximumLength: number): value is string | null {
  return value === null || isRequiredString(value, maximumLength);
}

function isSafeNonNegativeInteger(value: unknown): value is number {
  return typeof value === 'number' && Number.isSafeInteger(value) && value >= 0;
}

function isNonNegativeLong(value: unknown): value is bigint {
  return typeof value === 'bigint' && value >= 0n && value <= longMaximo;
}

function isDataHoraContrato(value: unknown): value is string {
  return typeof value === 'string'
    && /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$/.test(value)
    && Number.isFinite(dataHoraComparavel(value));
}

function isValidLatency(value: unknown): value is number | null {
  if (value === null) return true;
  if (typeof value !== 'number' || !Number.isFinite(value) || value < 0 || value > 999_999_999.999) {
    return false;
  }

  const scaledValue = value * 1000;
  const tolerance = Number.EPSILON * Math.max(1, Math.abs(scaledValue)) * 4;
  return Math.abs(scaledValue - Math.round(scaledValue)) <= tolerance;
}

function isConsumoIa(value: unknown): value is ConsumoIa {
  if (!isRecord(value)) return false;

  return isRequiredString(value.id, 64)
    && isDataHoraContrato(value.ocorridoEm)
    && isRequiredString(value.colaboradorId, 64)
    && isRequiredString(value.empresaId, 64)
    && isRequiredString(value.departamentoId, 64)
    && isRequiredString(value.ferramentaId, 64)
    && isRequiredString(value.modeloId, 64)
    && isRequiredString(value.aplicacao, 150)
    && isSafeNonNegativeInteger(value.quantidadeRequisicoes)
    && value.quantidadeRequisicoes <= inteiroMaximo
    && isNonNegativeLong(value.tokensEntrada)
    && isNonNegativeLong(value.tokensSaida)
    && isValidLatency(value.latenciaMs)
    && typeof value.status === 'string'
    && statusesConsumo.has(value.status as ConsumoIa['status'])
    && isOptionalString(value.projetoId, 64)
    && isOptionalString(value.centroCusto, 100);
}

function isPaginaConsumosIa(value: unknown): value is PaginaConsumosIa {
  if (!isRecord(value) || !Array.isArray(value.itens)) return false;

  if (!isSafeNonNegativeInteger(value.pagina)
    || value.pagina > inteiroMaximo
    || !isSafeNonNegativeInteger(value.tamanho)
    || value.tamanho < 1
    || value.tamanho > 100
    || !isNonNegativeLong(value.totalElementos)
    || !isSafeNonNegativeInteger(value.totalPaginas)
    || value.totalPaginas > inteiroMaximo) {
    return false;
  }

  const tamanho = BigInt(value.tamanho);
  const totalPaginasCalculado = value.totalElementos === 0n
    ? 0n
    : (value.totalElementos + tamanho - 1n) / tamanho;
  const totalPaginasEsperado = totalPaginasCalculado > BigInt(inteiroMaximo)
    ? BigInt(inteiroMaximo)
    : totalPaginasCalculado;

  return value.itens.every(isConsumoIa)
    && value.itens.length <= value.tamanho
    && BigInt(value.totalPaginas) === totalPaginasEsperado;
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
  if (anoNumero < 1 || anoNumero > 9999) return Number.NaN;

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
    parseResponse: parseConsumosResponse,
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
