import type { LucideIcon } from 'lucide-react';

interface MetricCardProps {
  title: string;
  description: string;
  icon: LucideIcon;
  tone: 'teal' | 'blue' | 'violet' | 'amber' | 'emerald' | 'rose';
}

const toneClasses: Record<MetricCardProps['tone'], string> = {
  teal: 'bg-maestro-teal/10 text-maestro-teal',
  blue: 'bg-sky-50 text-sky-700',
  violet: 'bg-violet-50 text-violet-700',
  amber: 'bg-amber-50 text-amber-700',
  emerald: 'bg-emerald-50 text-emerald-700',
  rose: 'bg-rose-50 text-rose-700',
};

export function MetricCard({ title, description, icon: Icon, tone }: MetricCardProps) {
  return (
    <article className="flex min-h-52 flex-col rounded-2xl border border-slate-200 bg-white p-5 shadow-sm">
      <div className="flex items-start justify-between gap-3">
        <span className={`flex h-10 w-10 items-center justify-center rounded-xl ${toneClasses[tone]}`}>
          <Icon size={19} aria-hidden="true" />
        </span>
        <span className="rounded-full bg-slate-100 px-2.5 py-1 text-[10px] font-semibold uppercase tracking-wide text-slate-500">Aguardando dados</span>
      </div>
      <h2 className="mt-5 text-sm font-semibold text-slate-600">{title}</h2>
      <p aria-label={`${title} ainda não calculado`} className="mt-1 font-poppins text-3xl font-semibold tracking-tight text-slate-300">—</p>
      <p className="mt-3 text-xs leading-5 text-slate-500">{description}</p>
      <div className="mt-auto border-t border-slate-100 pt-3 text-[11px] text-slate-400">A comparação do período aparecerá aqui.</div>
    </article>
  );
}
