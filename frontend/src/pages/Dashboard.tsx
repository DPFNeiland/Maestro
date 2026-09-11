import { FormEvent, useEffect, useRef, useState } from 'react';
import { ApiError } from '../services/api';
import {
  consultarConsumosIa,
  normalizarDataHora,
  validarPeriodoConsulta,
  type ConsultaConsumosIa,
  type PaginaConsumosIa,
} from '../services/consumosIa';

function formatarDataHora(valor: string) {
  return new Intl.DateTimeFormat('pt-BR', {
    dateStyle: 'short',
    timeStyle: 'medium',
  }).format(new Date(valor));
}

const statusLabel = {
  success: 'Sucesso',
  error: 'Erro',
  rate_limited: 'Limite excedido',
  timeout: 'Tempo esgotado',
};

export function Dashboard() {
  const [inicio, setInicio] = useState('');
  const [fim, setFim] = useState('');
  const [resultado, setResultado] = useState<PaginaConsumosIa | null>(null);
  const [filtrosAplicados, setFiltrosAplicados] = useState<ConsultaConsumosIa | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const activeRequest = useRef<AbortController | null>(null);
  const empresaDevId = import.meta.env.VITE_DEV_EMPRESA_ID?.trim() ?? '';
  const integracaoDisponivel = import.meta.env.DEV && Boolean(empresaDevId);

  useEffect(() => () => {
    activeRequest.current?.abort();
    activeRequest.current = null;
  }, []);

  function limparResultado() {
    setResultado(null);
    setFiltrosAplicados(null);
    setError(null);
  }

  async function carregarPagina(pagina: number, filtros: ConsultaConsumosIa) {
    activeRequest.current?.abort();
    const controller = new AbortController();
    activeRequest.current = controller;
    setIsLoading(true);
    setError(null);

    try {
      const dados = await consultarConsumosIa({
        ...filtros,
        pagina,
        tamanho: 20,
      }, controller.signal);

      if (activeRequest.current === controller) {
        setResultado(dados);
        setFiltrosAplicados(filtros);
      }
    } catch (caughtError) {
      if (caughtError instanceof DOMException && caughtError.name === 'AbortError') return;

      if (activeRequest.current === controller) {
        setResultado(null);
        setFiltrosAplicados(null);
        setError(
          caughtError instanceof ApiError
            ? caughtError.message
            : 'Não foi possível carregar os consumos de IA.',
        );
      }
    } finally {
      if (activeRequest.current === controller) {
        activeRequest.current = null;
        setIsLoading(false);
      }
    }
  }

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();

    if (!integracaoDisponivel) {
      setError('A consulta local não está configurada.');
      return;
    }

    if (!inicio || !fim) {
      setError('Informe o período da consulta.');
      return;
    }

    const filtros = {
      empresaId: empresaDevId,
      inicio: normalizarDataHora(inicio),
      fim: normalizarDataHora(fim),
    };
    const periodError = validarPeriodoConsulta(filtros.inicio, filtros.fim);

    if (periodError) {
      setError(periodError);
      return;
    }

    void carregarPagina(0, filtros);
  }

  return (
    <main className="min-h-screen bg-slate-50 px-6 py-12 font-inter text-maestro-navy">
      <div className="mx-auto max-w-6xl">
        <p className="text-sm font-medium text-maestro-teal">Área autenticada</p>
        <h1 className="mt-2 font-poppins text-3xl font-semibold">Consumo de IA</h1>
        <p className="mt-3 text-slate-600">
          Consulte os registros disponibilizados pela API do backend.
        </p>

        {!integracaoDisponivel ? (
          <p className="mt-8 rounded-lg border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-800" role="status">
            {import.meta.env.DEV
              ? 'Configure VITE_DEV_EMPRESA_ID para habilitar a consulta local.'
              : 'A consulta de consumo permanece desabilitada até a implementação de JWT/RBAC.'}
          </p>
        ) : (
          <form
            className="mt-8 grid gap-4 rounded-xl border border-slate-200 bg-white p-5 shadow-sm md:grid-cols-3"
            onSubmit={handleSubmit}
          >
            <label className="text-sm font-medium text-slate-700">
              Início
              <input
                className="mt-2 w-full rounded-lg border border-slate-300 px-3 py-2 font-normal"
                type="datetime-local"
                step="1"
                value={inicio}
                onChange={(event) => {
                  setInicio(event.target.value);
                  limparResultado();
                }}
                required
                disabled={isLoading}
              />
            </label>
            <label className="text-sm font-medium text-slate-700">
              Fim
              <input
                className="mt-2 w-full rounded-lg border border-slate-300 px-3 py-2 font-normal"
                type="datetime-local"
                step="1"
                value={fim}
                onChange={(event) => {
                  setFim(event.target.value);
                  limparResultado();
                }}
                required
                disabled={isLoading}
              />
            </label>
            <button
              className="self-end rounded-lg bg-maestro-teal px-4 py-2 font-semibold text-white transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-60"
              type="submit"
              disabled={isLoading}
            >
              {isLoading ? 'Consultando...' : 'Consultar'}
            </button>
          </form>
        )}

        {error && (
          <p className="mt-5 rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700" role="alert">
            {error}
          </p>
        )}

        {resultado && (
          <section className="mt-6 overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
            <div className="flex items-center justify-between border-b border-slate-200 px-5 py-4">
              <h2 className="font-poppins text-lg font-semibold">Registros encontrados</h2>
              <span className="text-sm text-slate-500">
                {resultado.totalElementos.toLocaleString('pt-BR')} no total
              </span>
            </div>

            {resultado.itens.length === 0 ? (
              <p className="px-5 py-8 text-center text-slate-500">
                Nenhum consumo encontrado no período informado.
              </p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead className="bg-slate-100 text-slate-600">
                    <tr>
                      <th className="px-4 py-3 font-semibold">Data</th>
                      <th className="px-4 py-3 font-semibold">Aplicação</th>
                      <th className="px-4 py-3 font-semibold">Departamento</th>
                      <th className="px-4 py-3 font-semibold">Requisições</th>
                      <th className="px-4 py-3 font-semibold">Tokens</th>
                      <th className="px-4 py-3 font-semibold">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {resultado.itens.map((consumo) => (
                      <tr key={consumo.id}>
                        <td className="whitespace-nowrap px-4 py-3">{formatarDataHora(consumo.ocorridoEm)}</td>
                        <td className="px-4 py-3">{consumo.aplicacao}</td>
                        <td className="px-4 py-3">{consumo.departamentoId}</td>
                        <td className="px-4 py-3">{consumo.quantidadeRequisicoes.toLocaleString('pt-BR')}</td>
                        <td className="px-4 py-3">
                          {(consumo.tokensEntrada + consumo.tokensSaida).toLocaleString('pt-BR')}
                        </td>
                        <td className="px-4 py-3">{statusLabel[consumo.status]}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}

            <div className="flex items-center justify-between border-t border-slate-200 px-5 py-4">
              <button
                className="rounded-lg border border-slate-300 px-3 py-2 text-sm disabled:cursor-not-allowed disabled:opacity-50"
                type="button"
                disabled={isLoading || resultado.pagina === 0}
                onClick={() => filtrosAplicados && void carregarPagina(resultado.pagina - 1, filtrosAplicados)}
              >
                Anterior
              </button>
              <span className="text-sm text-slate-500">
                Página {resultado.pagina + 1} de {Math.max(resultado.totalPaginas, 1)}
              </span>
              <button
                className="rounded-lg border border-slate-300 px-3 py-2 text-sm disabled:cursor-not-allowed disabled:opacity-50"
                type="button"
                disabled={isLoading || resultado.pagina + 1 >= resultado.totalPaginas}
                onClick={() => filtrosAplicados && void carregarPagina(resultado.pagina + 1, filtrosAplicados)}
              >
                Próxima
              </button>
            </div>
          </section>
        )}
      </div>
    </main>
  );
}
