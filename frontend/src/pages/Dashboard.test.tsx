import { act, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { Dashboard } from './Dashboard';
import * as consumosModule from '../services/consumosIa';
import { ApiError } from '../services/api';

const itemValido = {
  id: 'USAGE-001',
  ocorridoEm: '2026-09-01T10:00:00',
  colaboradorId: 'EMP-001',
  empresaId: 'COMP-001',
  departamentoId: 'DEP-001',
  ferramentaId: 'TOOL-001',
  modeloId: 'MODEL-001',
  aplicacao: 'Editor',
  quantidadeRequisicoes: 1,
  tokensEntrada: 100n,
  tokensSaida: 50n,
  latenciaMs: 200.5,
  status: 'success' as const,
  projetoId: null,
  centroCusto: null,
};

function consultarPeriodo(
  inicio = '2026-09-01T00:00:00',
  fim = '2026-09-02T00:00:00',
) {
  fireEvent.change(screen.getByLabelText('Início'), { target: { value: inicio } });
  fireEvent.change(screen.getByLabelText('Fim'), { target: { value: fim } });
  fireEvent.click(screen.getByRole('button', { name: 'Consultar' }));
}

function createDeferred<T>() {
  let resolve!: (value: T) => void;
  const promise = new Promise<T>((resolvePromise) => {
    resolve = resolvePromise;
  });

  return { promise, resolve };
}

describe('Dashboard', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    vi.stubEnv('VITE_DEV_EMPRESA_ID', 'COMP-001');
  });

  afterEach(() => {
    vi.unstubAllEnvs();
  });

  it('não consulta um período superior a 31 dias', () => {
    const consultar = vi.spyOn(consumosModule, 'consultarConsumosIa');
    render(<Dashboard />);

    consultarPeriodo('2026-09-01T00:00', '2026-10-03T00:00');

    expect(screen.getByRole('alert')).toHaveTextContent('não pode ultrapassar 31 dias');
    expect(consultar).not.toHaveBeenCalled();
  });

  it('informa quando a empresa de desenvolvimento não está configurada', () => {
    vi.stubEnv('VITE_DEV_EMPRESA_ID', '');

    render(<Dashboard />);

    expect(screen.getByRole('status')).toHaveTextContent(
      'Configure VITE_DEV_EMPRESA_ID para habilitar a consulta local.',
    );
    expect(screen.queryByRole('button', { name: 'Consultar' })).not.toBeInTheDocument();
  });

  it('apresenta o estado vazio retornado pela API', async () => {
    vi.spyOn(consumosModule, 'consultarConsumosIa').mockResolvedValue({
      itens: [],
      pagina: 0,
      tamanho: 20,
      totalElementos: 0n,
      totalPaginas: 0,
    });
    render(<Dashboard />);

    consultarPeriodo();

    await waitFor(() => {
      expect(screen.getByText('Nenhum consumo encontrado no período informado.')).toBeInTheDocument();
    });
    expect(consumosModule.consultarConsumosIa).toHaveBeenCalledWith(
      expect.objectContaining({ empresaId: 'COMP-001', pagina: 0, tamanho: 20 }),
      expect.any(AbortSignal),
    );
  });

  it('apresenta um erro controlado retornado pelo serviço', async () => {
    vi.spyOn(consumosModule, 'consultarConsumosIa')
      .mockRejectedValue(new ApiError('Serviço indisponível.', 503));
    render(<Dashboard />);

    consultarPeriodo();

    expect(await screen.findByRole('alert')).toHaveTextContent('Serviço indisponível.');
  });

  it('renderiza registros e consulta a próxima página com os mesmos filtros', async () => {
    const consultar = vi.spyOn(consumosModule, 'consultarConsumosIa')
      .mockResolvedValueOnce({
        itens: [{
          ...itemValido,
          tokensEntrada: 9_223_372_036_854_775_807n,
          tokensSaida: 1n,
        }],
        pagina: 0,
        tamanho: 20,
        totalElementos: 21n,
        totalPaginas: 2,
      })
      .mockResolvedValueOnce({
        itens: [{ ...itemValido, id: 'USAGE-021', aplicacao: 'Portal' }],
        pagina: 1,
        tamanho: 20,
        totalElementos: 21n,
        totalPaginas: 2,
      });
    render(<Dashboard />);

    consultarPeriodo();
    expect(await screen.findByText('Editor')).toBeInTheDocument();
    expect(screen.getByText(9_223_372_036_854_775_808n.toLocaleString('pt-BR'))).toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Próxima' }));

    await waitFor(() => {
      expect(consultar).toHaveBeenLastCalledWith(
        expect.objectContaining({
          empresaId: 'COMP-001',
          inicio: '2026-09-01T00:00:00',
          fim: '2026-09-02T00:00:00',
          pagina: 1,
          tamanho: 20,
        }),
        expect.any(AbortSignal),
      );
    });
    expect(await screen.findByText('Portal')).toBeInTheDocument();
  });

  it('cancela a requisição ativa ao desmontar a tela', async () => {
    let signalRecebido: AbortSignal | undefined;
    const pendente = new Promise<consumosModule.PaginaConsumosIa>(() => undefined);
    vi.spyOn(consumosModule, 'consultarConsumosIa').mockImplementation((_filtros, signal) => {
      signalRecebido = signal;
      return pendente;
    });
    const { unmount } = render(<Dashboard />);

    consultarPeriodo();
    await waitFor(() => expect(signalRecebido).toBeDefined());
    unmount();

    expect(signalRecebido?.aborted).toBe(true);
  });

  it('não deixa uma resposta antiga sobrescrever a mais recente', async () => {
    const primeiraResposta = createDeferred<consumosModule.PaginaConsumosIa>();
    const segundaResposta = createDeferred<consumosModule.PaginaConsumosIa>();
    let primeiroSignal: AbortSignal | undefined;
    vi.spyOn(consumosModule, 'consultarConsumosIa')
      .mockImplementationOnce((_filtros, signal) => {
        primeiroSignal = signal;
        return primeiraResposta.promise;
      })
      .mockImplementationOnce(() => segundaResposta.promise);
    render(<Dashboard />);

    consultarPeriodo();
    const form = document.querySelector('form');
    expect(form).not.toBeNull();
    fireEvent.submit(form!);
    expect(primeiroSignal?.aborted).toBe(true);

    await act(async () => {
      segundaResposta.resolve({
        itens: [{ ...itemValido, id: 'USAGE-RECENTE', aplicacao: 'Resultado recente' }],
        pagina: 0,
        tamanho: 20,
        totalElementos: 1n,
        totalPaginas: 1,
      });
    });
    expect(await screen.findByText('Resultado recente')).toBeInTheDocument();

    await act(async () => {
      primeiraResposta.resolve({
        itens: [{ ...itemValido, id: 'USAGE-ANTIGO', aplicacao: 'Resultado antigo' }],
        pagina: 0,
        tamanho: 20,
        totalElementos: 1n,
        totalPaginas: 1,
      });
    });
    expect(screen.queryByText('Resultado antigo')).not.toBeInTheDocument();
    expect(screen.getByText('Resultado recente')).toBeInTheDocument();
  });
});
