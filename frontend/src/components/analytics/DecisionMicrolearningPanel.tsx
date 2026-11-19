import { ArrowRight, CheckCircle2, Lightbulb, ShieldAlert } from 'lucide-react';
import { Link } from 'react-router-dom';
import type { DashboardData } from '../../services/dashboards';
import { deriveDecisionMicrolearnings, type DecisionMicrolearningSources, type MicrolearningAudience } from './decisionMicrolearning';

export type DecisionSourceStatus = 'loading' | 'ready' | 'error';
export interface DecisionSourcesStatus { budget: DecisionSourceStatus; recurrence: DecisionSourceStatus }

export function DecisionMicrolearningPanel({ data, audience, sources, sourcesStatus }: {
  data: DashboardData;
  audience: MicrolearningAudience;
  sources?: DecisionMicrolearningSources;
  sourcesStatus?: DecisionSourcesStatus;
}) {
  const lessons = deriveDecisionMicrolearnings(data, audience, sources);
  const scope = audience === 'MANAGER' ? 'seu departamento' : 'sua empresa';
  const sourceLoading = audience === 'ADMIN' && sourcesStatus
    ? Object.values(sourcesStatus).some((status) => status === 'loading') : false;
  const sourceError = audience === 'ADMIN' && sourcesStatus
    ? Object.values(sourcesStatus).some((status) => status === 'error') : false;
  return <section aria-labelledby="decision-microlearning-title" className="mt-8 rounded-2xl border border-[#c8dba7] bg-[#eef4df] p-5 sm:p-6">
    <header className="grid grid-cols-[64px_1fr] items-center gap-4 sm:grid-cols-[84px_1fr]">
      <img src="/maestro-mascote.png" alt="" aria-hidden="true" className="h-20 w-16 object-contain sm:h-24 sm:w-20" />
      <div><p className="text-[11px] font-semibold uppercase tracking-[0.16em] text-maestro-teal">Insight para decidir</p><h2 id="decision-microlearning-title" className="mt-1 font-poppins text-xl font-semibold text-maestro-navy">O que os sinais de {scope} pedem agora</h2><p className="mt-1 text-xs leading-5 text-slate-600">Somente evidências agregadas do seu escopo são usadas. Correlação não é apresentada como causa.</p></div>
    </header>
    {sourceError && <div role="alert" className="mt-5 flex items-start gap-3 rounded-xl border border-amber-200 bg-amber-50 p-4"><ShieldAlert className="mt-0.5 shrink-0 text-amber-700" size={19} aria-hidden="true"/><div><h3 className="text-sm font-semibold text-amber-900">Não foi possível verificar todos os sinais</h3><p className="mt-1 text-xs leading-5 text-amber-800">As lições disponíveis continuam visíveis, mas alertas de orçamento ou oportunidades de recorrência podem estar temporariamente ausentes. Tente novamente antes de concluir que não há sinal.</p></div></div>}
    {lessons.length === 0 ? sourceLoading
      ? <div role="status" className="mt-5 rounded-xl bg-white/80 p-4 text-sm text-slate-600">Verificando alertas e oportunidades da empresa…</div>
      : sourceError ? null
      : <div role="status" className="mt-5 flex items-start gap-3 rounded-xl bg-white/80 p-4"><CheckCircle2 className="mt-0.5 shrink-0 text-emerald-700" size={19} aria-hidden="true"/><div><h3 className="text-sm font-semibold text-maestro-navy">Nenhum sinal acionou uma lição neste período</h3><p className="mt-1 text-xs leading-5 text-slate-600">Isso significa apenas que os limites documentados não foram atingidos com dados conclusivos — não é uma garantia de ausência de risco.</p></div></div>
      : <div className="mt-5 grid gap-4">{lessons.map((lesson) => <article key={lesson.id} data-insight-id={lesson.id} className="rounded-xl bg-white p-5 shadow-sm">
        <div className="flex items-start gap-3"><span className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-lg ${lesson.severity === 'critical' ? 'bg-rose-100 text-rose-700' : lesson.severity === 'opportunity' ? 'bg-sky-100 text-sky-700' : 'bg-amber-100 text-amber-700'}`}>{lesson.severity === 'opportunity' ? <Lightbulb size={18} aria-hidden="true"/> : <ShieldAlert size={18} aria-hidden="true"/>}</span><div><p className="text-[10px] font-semibold uppercase tracking-wider text-slate-500">Evidência observada · {lesson.metricId}</p><h3 className="mt-1 font-semibold text-maestro-navy">{lesson.title}</h3><p className="mt-1 text-sm text-slate-700">{lesson.evidence}</p></div></div>
        <div className="mt-4 grid gap-4 lg:grid-cols-2"><div><h4 className="text-xs font-semibold uppercase tracking-wide text-maestro-teal">O que o sinal indica</h4><p className="mt-1 text-sm leading-6 text-slate-600">{lesson.meaning}</p><h4 className="mt-3 text-xs font-semibold uppercase tracking-wide text-maestro-teal">Confira antes de agir</h4><ul className="mt-1 list-disc space-y-1 pl-4 text-sm leading-6 text-slate-600">{lesson.checks.map((check) => <li key={check}>{check}</li>)}</ul></div><div><h4 className="text-xs font-semibold uppercase tracking-wide text-maestro-teal">Opções de decisão e riscos</h4><ul className="mt-1 space-y-2">{lesson.options.map((option) => <li key={option.decision} className="rounded-lg bg-slate-50 p-3 text-sm text-slate-700"><strong>{option.decision}</strong><span className="mt-1 block text-xs leading-5 text-slate-500">Risco: {option.risk}</span></li>)}</ul></div></div>
        <div className="mt-4 border-t border-slate-100 pt-4"><p className="text-xs text-slate-500"><strong className="text-slate-700">Recomendação de apoio:</strong> use a ação abaixo para conferir a evidência antes de decidir.</p><Link to={lesson.action.href} className="mt-2 inline-flex min-h-10 items-center gap-2 rounded-lg bg-maestro-navy px-4 text-xs font-semibold text-white">{lesson.action.label}<ArrowRight size={14} aria-hidden="true"/></Link></div>
      </article>)}</div>}
  </section>;
}
