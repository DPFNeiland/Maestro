import type { DashboardData, DashboardMetric } from '../../services/dashboards';
import type { FinOpsAlert } from '../../services/alerts';
import type { RecurrenceList } from '../../services/recurrenceOpportunities';
import { deriveDashboardRiskSignals } from './dashboardInsights';

export type MicrolearningAudience = 'ADMIN' | 'MANAGER';
export type MicrolearningSeverity = 'attention' | 'critical' | 'opportunity';

export interface DecisionOption {
  decision: string;
  risk: string;
}

export interface DecisionMicrolearning {
  id: 'budget' | 'policy' | 'success' | 'recurrence';
  metricId: 'MET-01' | 'MET-04' | 'MET-07' | 'MET-09';
  severity: MicrolearningSeverity;
  title: string;
  evidence: string;
  meaning: string;
  checks: string[];
  options: DecisionOption[];
  action: { label: string; href: string };
}

export const MICROLEARNING_THRESHOLDS = {
  successDropPercentagePoints: 5,
} as const;

export interface DecisionMicrolearningSources {
  budgetAlert?: FinOpsAlert | null;
  recurrence?: RecurrenceList | null;
}

const number = new Intl.NumberFormat('pt-BR', { maximumFractionDigits: 1 });

function metric(data: DashboardData, id: string): DashboardMetric | undefined {
  return data.metrics.find((item) => item.metricId === id);
}

function comparableValues(data: DashboardData, id: string) {
  const item = metric(data, id);
  const current = item?.atual;
  const previous = item?.anterior;
  if (!current || !previous || current.status !== 'CONCLUSIVO' || previous.status !== 'CONCLUSIVO'
    || current.valor === null || previous.valor === null || current.unidade !== previous.unidade
    || data.formulaVersion !== data.previousFormulaVersion) return null;
  return { current: current.valor, previous: previous.valor };
}

function currentValue(data: DashboardData, id: string) {
  const current = metric(data, id)?.atual;
  return current?.status === 'CONCLUSIVO' && current.valor !== null && current.valor >= 0 ? current.valor : null;
}

function coverage(data: DashboardData, id: string) {
  const value = metric(data, id)?.atual?.cobertura;
  if (!value) return 'cobertura não informada';
  if (value.percentual !== null) return `${number.format(value.percentual)}% de cobertura`;
  return `${value.comDadosObrigatorios} de ${value.total} registros com dados obrigatórios`;
}

function scopedSubject(audience: MicrolearningAudience) {
  return audience === 'MANAGER' ? 'do departamento' : 'da empresa';
}

function detailsHref(audience: MicrolearningAudience) {
  return audience === 'MANAGER' ? '/gestor/detalhes-de-uso' : '/admin/metricas';
}

export function deriveDecisionMicrolearnings(
  data: DashboardData,
  audience: MicrolearningAudience,
  sources: DecisionMicrolearningSources = {},
): DecisionMicrolearning[] {
  const scoped = scopedSubject(audience);
  const lessons: DecisionMicrolearning[] = [];
  const budgetAlert = audience === 'ADMIN' && sources.budgetAlert?.categoria === 'ORCAMENTO'
    ? sources.budgetAlert : null;
  if (budgetAlert) {
    const critical = budgetAlert.severidade === 'CRITICO';
    const budgetEvidence = budgetAlert.evidencias.find(({ chave }) => chave === 'percentualConsumido')
      ?? budgetAlert.evidencias[0];
    lessons.push({
      id: 'budget', metricId: 'MET-07', severity: critical ? 'critical' : 'attention',
      title: critical ? 'Orçamento próximo do limite' : 'Orçamento pede acompanhamento',
      evidence: `${budgetEvidence.rotulo}: ${budgetEvidence.valor}${budgetEvidence.unidade ?? ''}, conforme alerta FinOps ${budgetAlert.severidade.toLowerCase()} do período ${budgetAlert.periodo}.`,
      meaning: 'O ritmo observado pode reduzir a margem disponível até o encerramento do período; ele não prova desperdício.',
      checks: ['Confira dias restantes, cobertura dos dados e concentração por ferramenta.', 'Compare o consumo com entregas e prioridades previstas para o período.'],
      options: [
        { decision: 'Manter o plano e acompanhar com maior frequência.', risk: 'O limite pode ser atingido antes do fim do período.' },
        { decision: 'Repriorizar ferramentas ou atividades não essenciais.', risk: 'Uma restrição ampla pode afetar trabalhos legítimos.' },
      ],
      action: { label: 'Revisar métricas de custo', href: detailsHref(audience) },
    });
  }

  const policy = currentValue(data, 'MET-09');
  const policySignal = deriveDashboardRiskSignals(data).find(({ metricId }) => metricId === 'MET-09');
  if (policy !== null && policySignal?.state === 'risk') {
    lessons.push({
      id: 'policy', metricId: 'MET-09', severity: 'attention', title: 'Uso fora das regras foi observado',
      evidence: `${number.format(policy)}% das chamadas agregadas ${scoped} foram classificadas fora das regras de uso (${coverage(data, 'MET-09')}).`,
      meaning: 'Há incompatibilidades com regras ativas. O indicador não identifica intenção nem atribui responsabilidade individual.',
      checks: ['Confira a regra acionada, o período e a cobertura antes de alterar a política.', 'Valide se a regra e os modelos autorizados ainda refletem o processo real.'],
      options: [
        { decision: 'Manter a regra e orientar a equipe.', risk: 'Sem orientação clara, ocorrências semelhantes podem continuar.' },
        { decision: 'Revisar a política após validação de negócio.', risk: 'Flexibilizar sem evidência suficiente pode ampliar exposição.' },
      ],
      action: { label: audience === 'MANAGER' ? 'Examinar uso do departamento' : 'Examinar alertas e métricas', href: detailsHref(audience) },
    });
  }

  const success = comparableValues(data, 'MET-04');
  if (success && success.previous - success.current >= MICROLEARNING_THRESHOLDS.successDropPercentagePoints) {
    const drop = success.previous - success.current;
    lessons.push({
      id: 'success', metricId: 'MET-04', severity: 'attention', title: 'Taxa de sucesso caiu no período',
      evidence: `A taxa agregada ${scoped} caiu ${number.format(drop)} pontos percentuais, de ${number.format(success.previous)}% para ${number.format(success.current)}% (${coverage(data, 'MET-04')}).`,
      meaning: 'A queda sinaliza mais respostas técnicas malsucedidas; a comparação, isoladamente, não determina a causa.',
      checks: ['Confira cobertura, mudança de ferramenta e alterações no volume de chamadas.', 'Verifique se os períodos foram calculados com a mesma fórmula.'],
      options: [
        { decision: 'Investigar ferramentas e fluxos com maior variação.', risk: 'Agir só pelo agregado pode direcionar a análise ao lugar errado.' },
        { decision: 'Observar mais um período antes de intervir.', risk: 'Uma degradação persistente pode demorar mais para ser tratada.' },
      ],
      action: { label: 'Comparar indicadores técnicos', href: detailsHref(audience) },
    });
  }

  const recurrence = audience === 'ADMIN' && sources.recurrence?.estado === 'OPORTUNIDADE_DISPONIVEL'
    ? sources.recurrence : null;
  if (recurrence && recurrence.oportunidades.length > 0) {
    const calls = recurrence.oportunidades.reduce((total, item) => total + item.chamadas, 0);
    const contextLabel = recurrence.oportunidades.length === 1 ? 'contexto' : 'contextos';
    const recurrencePeriod = recurrence.periodo.inicioInclusivo.slice(0, 7);
    lessons.push({
      id: 'recurrence', metricId: 'MET-01', severity: 'opportunity', title: 'Possível oportunidade de recorrência',
      evidence: `${recurrence.oportunidades.length} ${contextLabel} ${scoped} ${recurrence.oportunidades.length === 1 ? 'atingiu' : 'atingiram'} o limite oficial de ${recurrence.minimoChamadas} chamadas, somando ${number.format(calls)} chamadas contextualizadas em ${recurrencePeriod}.`,
      meaning: 'A recorrência por projeto e aplicação pode justificar investigar um fluxo repetitivo, mas não comprova que uma automação seja adequada.',
      checks: ['Confira se o crescimento é recorrente e se está concentrado em um processo estável.', 'Valide impacto, exceções e supervisão humana antes de automatizar.'],
      options: [
        { decision: 'Avaliar uma recomendação de automação.', risk: 'Automatizar um fluxo instável pode multiplicar erros.' },
        { decision: 'Manter o processo e coletar mais evidências.', risk: 'A oportunidade de reduzir trabalho repetitivo pode ser adiada.' },
      ],
      action: { label: 'Ver recomendações do agente', href: '/admin/oportunidades-processos' },
    });
  }
  return lessons;
}
