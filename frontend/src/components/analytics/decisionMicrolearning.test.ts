import { describe, expect, it } from 'vitest';
import { dashboardFixture } from '../../test/fixtures/dashboard';
import { deriveDecisionMicrolearnings } from './decisionMicrolearning';
import type { FinOpsAlert } from '../../services/alerts';
import type { RecurrenceList } from '../../services/recurrenceOpportunities';

const budgetAlert: FinOpsAlert = {
  id: 'ALERT-1', periodo: '2026-09', categoria: 'ORCAMENTO', severidade: 'CRITICO', status: 'ATIVO',
  titulo: 'Orçamento crítico', causa: 'Limite alcançado',
  evidencias: [{ chave: 'percentualConsumido', rotulo: 'Percentual consumido', valor: '95', unidade: '%' }],
  acaoRecomendada: 'Revisar consumo', referenciaOrigem: 'budget:2026-09',
  criadoEm: '2026-09-15T00:00:00Z', atualizadoEm: '2026-09-15T00:00:00Z', resolvidoEm: null,
};
const recurrence: RecurrenceList = {
  empresaId: 'COMP-1', periodo: { inicioInclusivo: '2026-09-01T00:00:00Z', fimExclusivo: '2026-10-01T00:00:00Z' },
  fonte: 'AI_USAGE_LOGS', versaoRegra: 'recorrencia-contexto-v1', minimoChamadas: 10,
  cobertura: { chamadasElegiveis: 30, chamadasContextualizadas: 25 }, estado: 'OPORTUNIDADE_DISPONIVEL',
  oportunidades: [{ contextoId: 'CTX-1', titulo: 'Contexto recorrente', chamadas: 12 }],
};

function withValues(values: Record<string, { current: number | null; previous?: number | null }>) {
  const fixture = dashboardFixture();
  return {
    ...fixture,
    metrics: fixture.metrics.map((metric) => {
      const value = values[metric.metricId];
      if (!value) return metric;
      return {
        ...metric,
        atual: { ...metric.atual!, valor: value.current, status: value.current === null ? 'INCONCLUSIVO' as const : 'CONCLUSIVO' as const },
        anterior: value.previous === undefined ? metric.anterior : {
          ...metric.anterior!, valor: value.previous, status: value.previous === null ? 'INCONCLUSIVO' as const : 'CONCLUSIVO' as const,
        },
      };
    }),
  };
}

describe('decision microlearning triggers', () => {
  it('triggers budget only from the persisted FinOps alert', () => {
    const data = withValues({ 'MET-07': { current: 99 }, 'MET-09': { current: 0 } });
    expect(deriveDecisionMicrolearnings(data, 'ADMIN').some(({ id }) => id === 'budget')).toBe(false);
    expect(deriveDecisionMicrolearnings(data, 'ADMIN', { budgetAlert }).find(({ id }) => id === 'budget')).toMatchObject({
      severity: 'critical', evidence: expect.stringContaining('95%'),
    });
    expect(deriveDecisionMicrolearnings(data, 'MANAGER', { budgetAlert }).some(({ id }) => id === 'budget')).toBe(false);
  });

  it('triggers policy use only above zero and keeps evidence aggregated', () => {
    const none = deriveDecisionMicrolearnings(withValues({ 'MET-09': { current: 0 } }), 'MANAGER');
    const policy = deriveDecisionMicrolearnings(withValues({ 'MET-09': { current: 0.1 } }), 'MANAGER').find(({ id }) => id === 'policy');
    expect(none.some(({ id }) => id === 'policy')).toBe(false);
    expect(policy?.evidence).toContain('departamento');
    expect(JSON.stringify(policy)).not.toMatch(/nome|email|funcionárioId|prompt|token/i);
  });

  it('makes partial metric coverage explicit in observed evidence', () => {
    const data = withValues({ 'MET-09': { current: 2 } });
    const met09 = data.metrics.find(({ metricId }) => metricId === 'MET-09')!;
    met09.atual!.cobertura = { ...met09.atual!.cobertura, percentual: 40, completa: false };
    expect(deriveDecisionMicrolearnings(data, 'MANAGER').find(({ id }) => id === 'policy')?.evidence).toContain('40% de cobertura');
  });

  it('triggers a success lesson for a comparable drop of five percentage points', () => {
    const below = deriveDecisionMicrolearnings(withValues({ 'MET-04': { current: 90.1, previous: 95 } }), 'ADMIN');
    const atLimit = deriveDecisionMicrolearnings(withValues({ 'MET-04': { current: 90, previous: 95 } }), 'ADMIN');
    expect(below.some(({ id }) => id === 'success')).toBe(false);
    expect(atLimit.find(({ id }) => id === 'success')?.meaning).toContain('não determina a causa');
  });

  it('triggers recurrence only from an official contextual opportunity for the tenant admin', () => {
    const data = withValues({ 'MET-01': { current: 1000, previous: 1 } });
    expect(deriveDecisionMicrolearnings(data, 'ADMIN').some(({ id }) => id === 'recurrence')).toBe(false);
    expect(deriveDecisionMicrolearnings(data, 'MANAGER', { recurrence }).some(({ id }) => id === 'recurrence')).toBe(false);
    expect(deriveDecisionMicrolearnings(data, 'ADMIN', { recurrence }).find(({ id }) => id === 'recurrence')).toMatchObject({
      evidence: expect.stringMatching(/1 contexto da empresa atingiu.*limite oficial de 10 chamadas.*2026-09/), action: { href: '/admin/oportunidades-processos' },
    });
  });

  it('provides meaning, checks, decisions, risks and valid actions for every triggered lesson', () => {
    const data = withValues({ 'MET-04': { current: 80, previous: 90 }, 'MET-09': { current: 2 } });
    const lessons = deriveDecisionMicrolearnings(data, 'ADMIN', { budgetAlert, recurrence });
    expect(lessons.map(({ id }) => id)).toEqual(['budget', 'policy', 'success', 'recurrence']);
    lessons.forEach((lesson) => {
      expect(lesson.meaning.length).toBeGreaterThan(20);
      expect(lesson.checks).toHaveLength(2);
      expect(lesson.options).toHaveLength(2);
      expect(lesson.options.every(({ risk }) => risk.length > 0)).toBe(true);
      expect(lesson.action.href).toMatch(/^\/(admin|gestor)\//);
    });
  });

  it('does not trigger trend lessons for incomparable formulas or inconclusive data', () => {
    const data = withValues({ 'MET-04': { current: null, previous: 95 }, 'MET-07': { current: null }, 'MET-09': { current: null } });
    expect(deriveDecisionMicrolearnings({ ...data, previousFormulaVersion: 'old' }, 'ADMIN')).toEqual([]);
  });
});
