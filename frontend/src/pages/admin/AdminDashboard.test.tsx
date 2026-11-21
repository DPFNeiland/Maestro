import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import * as dashboards from '../../services/dashboards';
import * as people from '../../services/people';
import * as ranking from '../../services/ranking';
import * as departments from '../../services/departments';
import * as alerts from '../../services/alerts';
import * as recurrence from '../../services/recurrenceOpportunities';
import { dashboardFixture } from '../../test/fixtures/dashboard';
import { useAuthStore } from '../../store/authStore';
import { usePlatformCompanyStore } from '../../store/platformCompanyStore';
import { useAnalysisFilters } from '../../store/analysisFilters';
import { AdminDashboard } from './AdminDashboard';

vi.mock('../../components/layout/AppShell', () => ({
  AppShell: ({ children }: { children: React.ReactNode }) => <>{children}</>,
}));
vi.mock('../../services/dashboards');
vi.mock('../../services/people');
vi.mock('../../services/ranking');
vi.mock('../../services/departments');
vi.mock('../../services/alerts');
vi.mock('../../services/recurrenceOpportunities');

describe('AdminDashboard', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    usePlatformCompanyStore.getState().clearCompany();
    useAnalysisFilters.getState().clear();
    vi.mocked(dashboards.getAdminDashboardFilterOptions).mockResolvedValue({ tools: [] });
    vi.mocked(departments.listDepartments).mockResolvedValue({ itens: [{ id: 'DEP-1', nome: 'Produto', empresaId: 'COMP-1', empresaNome: 'Empresa', gerenteId: null, gerenteNome: null, gerenteEmail: null, colaboradoresAtivos: 3, ativo: true }], total: 1, pagina: 0, tamanho: 100, totalPaginas: 1 });
    vi.mocked(dashboards.getPlatformAdminDashboardFilterOptions).mockResolvedValue({ tools: [] });
    vi.mocked(alerts.listAlerts).mockResolvedValue({ itens: [], pagina: 0, tamanho: 100, totalElementos: 0n, totalPaginas: 0, totaisPorStatus: { ativos: 0n, resolvidos: 0n } });
    vi.mocked(recurrence.getRecurrenceOpportunities).mockResolvedValue({ empresaId: 'COMP-1', periodo: { inicioInclusivo: '2026-09-01T00:00:00Z', fimExclusivo: '2026-10-01T00:00:00Z' }, fonte: 'AI_USAGE_LOGS', versaoRegra: 'recorrencia-contexto-v1', minimoChamadas: 10, cobertura: { chamadasElegiveis: 0, chamadasContextualizadas: 0 }, estado: 'DADOS_INSUFICIENTES', oportunidades: [] });
  });

  it('permite ao administrador da plataforma selecionar qualquer empresa autorizada e consultar pelo BFF privilegiado', async () => {
    vi.mocked(people.getPeopleCatalogs).mockResolvedValue({
      empresas: [
        { id: 'COMP-1', nome: 'Empresa Um', empresaId: 'COMP-1' },
        { id: 'COMP-2', nome: 'Empresa Dois', empresaId: 'COMP-2' },
      ], departamentos: [], cargos: [],
    });
    vi.mocked(dashboards.getPlatformAdminDashboard).mockResolvedValue(dashboardFixture());
    useAuthStore.setState({
      token: 'token', initialized: true,
      user: { id: 'PLATFORM-1', name: 'Admin Plataforma', role: 'ADMIN', accessRole: 'PLATFORM_ADMIN', company: null },
    });

    render(<MemoryRouter><AdminDashboard /></MemoryRouter>);

    const selector = await screen.findByLabelText('Empresa');
    fireEvent.change(selector, { target: { value: 'COMP-2' } });
    expect(await screen.findByRole('heading', { name: 'Empresa Dois' })).toBeInTheDocument();
    expect(usePlatformCompanyStore.getState().selectedCompany).toEqual({ id: 'COMP-2', name: 'Empresa Dois' });
    expect(dashboards.getPlatformAdminDashboard).toHaveBeenCalledWith(
      { period: 'BIMONTHLY', companyId: 'COMP-2' }, expect.any(AbortSignal),
    );
    expect(dashboards.getAdminDashboard).not.toHaveBeenCalled();
    expect(screen.queryByRole('heading', { name: /O que os sinais de sua empresa pedem agora/ })).not.toBeInTheDocument();
  });

  it('consulta o dashboard da própria empresa para o tenant admin', async () => {
    const dashboard = dashboardFixture();
    const departmentDashboard = { ...dashboard, metrics: dashboard.metrics.map((metric) => metric.metricId === 'MET-09'
      ? { ...metric, atual: { ...metric.atual!, valor: 7 } } : metric) };
    vi.mocked(dashboards.getAdminDashboard).mockImplementation((filters) => Promise.resolve(filters?.departmentId ? departmentDashboard : dashboard));
    vi.mocked(alerts.listAlerts).mockResolvedValue({
      itens: [{ id: 'ALERT-1', periodo: useAnalysisFilters.getState().referenceMonth, categoria: 'ORCAMENTO', severidade: 'AVISO', status: 'ATIVO', titulo: 'Orçamento em atenção', causa: 'Consumo elevado', evidencias: [{ chave: 'percentualConsumido', rotulo: 'Percentual consumido', valor: '75', unidade: '%' }], acaoRecomendada: 'Revisar consumo', referenciaOrigem: 'budget:test', criadoEm: '2026-09-15T00:00:00Z', atualizadoEm: '2026-09-15T00:00:00Z', resolvidoEm: null }],
      pagina: 0, tamanho: 100, totalElementos: 1n, totalPaginas: 1, totaisPorStatus: { ativos: 1n, resolvidos: 0n },
    });
    vi.mocked(recurrence.getRecurrenceOpportunities).mockResolvedValue({ empresaId: 'COMP-1', periodo: { inicioInclusivo: '2026-09-01T00:00:00Z', fimExclusivo: '2026-10-01T00:00:00Z' }, fonte: 'AI_USAGE_LOGS', versaoRegra: 'recorrencia-contexto-v1', minimoChamadas: 10, cobertura: { chamadasElegiveis: 12, chamadasContextualizadas: 12 }, estado: 'OPORTUNIDADE_DISPONIVEL', oportunidades: [{ contextoId: 'CTX-1', titulo: 'Contexto recorrente', chamadas: 12 }] });
    vi.mocked(people.getPeopleCatalogs).mockResolvedValue({
      empresas: [{ id: 'COMP-1', nome: 'Empresa', empresaId: 'COMP-1' }],
      departamentos: [{ id: 'DEP-1', nome: 'Produto', empresaId: 'COMP-1' }], cargos: [],
    });
    vi.mocked(ranking.getCompanyAdminRanking).mockResolvedValue({
      formulaVersion: 'ranking-v2-zscore-1',
      periodo: { inicioInclusivo: '2026-08-01T00:00:00', fimExclusivo: '2026-10-01T00:00:00' },
      pesos: { met03: 3, met04: 3, met09: 3, configurado: false },
      metricas: [], quantidadePosicoes: 1, colaboradores: [],
    });
    useAuthStore.setState({
      token: 'token', initialized: true,
      user: { id: 'ADMIN-1', name: 'Admin Empresa', role: 'ADMIN', accessRole: 'TENANT_ADMIN', company: { id: 'COMP-1', name: 'Empresa' } },
    });

    render(<MemoryRouter><AdminDashboard /></MemoryRouter>);

    expect(await screen.findByText('75%')).toBeInTheDocument();
    expect(screen.getByText('Adoção de IA')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: /O que os sinais de sua empresa pedem agora/ })).toBeInTheDocument();
    expect(screen.getByText(/· empresa inteira/)).toBeInTheDocument();
    expect(screen.queryByText('Custo sem modelo')).not.toBeInTheDocument();
    expect(alerts.listAlerts).toHaveBeenCalledWith(expect.objectContaining({ categorias: ['ORCAMENTO'], status: 'ATIVO' }), expect.any(AbortSignal));
    expect(recurrence.getRecurrenceOpportunities).toHaveBeenCalledWith(useAnalysisFilters.getState().referenceMonth, expect.any(AbortSignal));
    expect(await screen.findByText(/conforme alerta FinOps aviso/)).toBeInTheDocument();
    expect(await screen.findByText(/1 contexto da empresa atingiu/)).toBeInTheDocument();
    expect(dashboards.getAdminDashboard).toHaveBeenCalledWith({ period: 'SEMESTERLY', referenceMonth: useAnalysisFilters.getState().referenceMonth }, expect.any(AbortSignal));
    expect(await screen.findByRole('heading', { name: 'Colaboradores em destaque' })).toBeInTheDocument();
    expect(ranking.getCompanyAdminRanking).not.toHaveBeenCalled();
    useAnalysisFilters.getState().setReferenceMonth('2026-07');
    useAnalysisFilters.getState().setDepartmentId('DEP-1');
    await waitFor(() => expect(dashboards.getAdminDashboard).toHaveBeenCalledWith(
      { period: 'SEMESTERLY', referenceMonth: '2026-07', departmentId: 'DEP-1' }, expect.any(AbortSignal),
    ));
    await waitFor(() => expect(ranking.getCompanyAdminRanking).toHaveBeenCalledWith(
      'SEMESTERLY', 'DEP-1', expect.any(AbortSignal), '2026-07',
    ));
    await waitFor(() => expect(document.querySelector('[data-insight-id="policy"]')).toHaveTextContent('2%'));
    expect(document.querySelector('[data-insight-id="policy"]')).not.toHaveTextContent('7%');
    expect(await screen.findByText(/· Produto/)).toBeInTheDocument();
    expect(screen.queryByText(/· empresa inteira/)).not.toBeInTheDocument();
  });
});
