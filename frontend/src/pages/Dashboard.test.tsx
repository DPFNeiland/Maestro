import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { Dashboard } from './Dashboard';
import * as consumosModule from '../services/consumosIa';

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

    fireEvent.change(screen.getByLabelText('Início'), {
      target: { value: '2026-09-01T00:00' },
    });
    fireEvent.change(screen.getByLabelText('Fim'), {
      target: { value: '2026-10-03T00:00' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Consultar' }));

    expect(screen.getByRole('alert')).toHaveTextContent('não pode ultrapassar 31 dias');
    expect(consultar).not.toHaveBeenCalled();
  });

  it('apresenta o estado vazio retornado pela API', async () => {
    vi.spyOn(consumosModule, 'consultarConsumosIa').mockResolvedValue({
      itens: [],
      pagina: 0,
      tamanho: 20,
      totalElementos: 0,
      totalPaginas: 0,
    });
    render(<Dashboard />);

    fireEvent.change(screen.getByLabelText('Início'), {
      target: { value: '2026-09-01T00:00:00' },
    });
    fireEvent.change(screen.getByLabelText('Fim'), {
      target: { value: '2026-09-02T00:00:00' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Consultar' }));

    await waitFor(() => {
      expect(screen.getByText('Nenhum consumo encontrado no período informado.')).toBeInTheDocument();
    });
    expect(consumosModule.consultarConsumosIa).toHaveBeenCalledWith(
      expect.objectContaining({ empresaId: 'COMP-001', pagina: 0, tamanho: 20 }),
      expect.any(AbortSignal),
    );
  });
});
