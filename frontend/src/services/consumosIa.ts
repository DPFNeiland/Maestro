import { apiRequest } from './api';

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

export function consultarConsumosIa(filtros: ConsultaConsumosIa, signal?: AbortSignal) {
  const params = new URLSearchParams({
    empresaId: filtros.empresaId,
    inicio: filtros.inicio,
    fim: filtros.fim,
    pagina: String(filtros.pagina ?? 0),
    tamanho: String(filtros.tamanho ?? 20),
  });

  return apiRequest<PaginaConsumosIa>(`/api/v1/consumos-ia?${params.toString()}`, {
    method: 'GET',
    signal,
  });
}
