import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it } from 'vitest';
import { dashboardFixture } from '../../test/fixtures/dashboard';
import { DecisionMicrolearningPanel } from './DecisionMicrolearningPanel';

function withoutSignals() {
  const fixture = dashboardFixture();
  return { ...fixture, metrics: fixture.metrics.map((metric) => {
    const current = metric.metricId === 'MET-07' || metric.metricId === 'MET-09' ? 0 : metric.atual!.valor;
    return { ...metric, atual: { ...metric.atual!, valor: current } };
  }) };
}

describe('DecisionMicrolearningPanel', () => {
  it('renders the four required lesson sections and an existing action', () => {
    const fixture = dashboardFixture();
    render(<MemoryRouter><DecisionMicrolearningPanel data={fixture} audience="MANAGER" /></MemoryRouter>);
    expect(screen.getByRole('heading', { name: /O que os sinais de seu departamento pedem agora/ })).toBeInTheDocument();
    expect(screen.getByText(/Evidência observada · MET-09/)).toBeInTheDocument();
    expect(screen.getByText('O que o sinal indica')).toBeInTheDocument();
    expect(screen.getByText('Confira antes de agir')).toBeInTheDocument();
    expect(screen.getByText('Opções de decisão e riscos')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: /Examinar uso do departamento/ })).toHaveAttribute('href', '/gestor/detalhes-de-uso');
    expect(screen.getByText(/Correlação não é apresentada como causa/)).toBeInTheDocument();
  });

  it('renders an explicit no-signal state without claiming there is no risk', () => {
    render(<MemoryRouter><DecisionMicrolearningPanel data={withoutSignals()} audience="ADMIN" sourcesStatus={{ budget: 'ready', recurrence: 'ready' }} /></MemoryRouter>);
    expect(screen.getByRole('status')).toHaveTextContent('Nenhum sinal acionou uma lição');
    expect(screen.getByRole('status')).toHaveTextContent('não é uma garantia de ausência de risco');
  });

  it('does not present no-signal while corporate sources are loading', () => {
    render(<MemoryRouter><DecisionMicrolearningPanel data={withoutSignals()} audience="ADMIN" sourcesStatus={{ budget: 'loading', recurrence: 'ready' }} /></MemoryRouter>);
    expect(screen.getByRole('status')).toHaveTextContent('Verificando alertas e oportunidades');
    expect(screen.queryByText(/Nenhum sinal acionou/)).not.toBeInTheDocument();
  });

  it('reports partial source failure instead of converting it to no-signal', () => {
    render(<MemoryRouter><DecisionMicrolearningPanel data={withoutSignals()} audience="ADMIN" sourcesStatus={{ budget: 'error', recurrence: 'ready' }} /></MemoryRouter>);
    expect(screen.getByRole('alert')).toHaveTextContent('Não foi possível verificar todos os sinais');
    expect(screen.queryByText(/Nenhum sinal acionou/)).not.toBeInTheDocument();
  });
});
