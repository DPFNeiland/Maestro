import { Database, type LucideIcon } from 'lucide-react';
import type { PropsWithChildren } from 'react';

interface AnalysisSectionProps extends PropsWithChildren {
  title: string;
  description: string;
  className?: string;
}

export function AnalysisSection({ title, description, className = '', children }: AnalysisSectionProps) {
  return (
    <section className={`rounded-2xl border border-slate-200 bg-white p-5 shadow-sm sm:p-6 ${className}`}>
      <div>
        <h2 className="font-poppins text-base font-semibold text-maestro-navy">{title}</h2>
        <p className="mt-1 text-xs leading-5 text-slate-500">{description}</p>
      </div>
      <div className="mt-5">{children}</div>
    </section>
  );
}

interface EmptyAnalysisStateProps {
  title: string;
  description: string;
  icon?: LucideIcon;
  compact?: boolean;
}

export function EmptyAnalysisState({ title, description, icon: Icon = Database, compact = false }: EmptyAnalysisStateProps) {
  return (
    <div className={`flex flex-col items-center justify-center rounded-xl border border-dashed border-slate-300 bg-slate-50/70 px-5 text-center ${compact ? 'min-h-40 py-6' : 'min-h-64 py-8'}`}>
      <span className="flex h-11 w-11 items-center justify-center rounded-xl bg-white text-slate-400 shadow-sm ring-1 ring-slate-200">
        <Icon size={20} aria-hidden="true" />
      </span>
      <p className="mt-4 text-sm font-semibold text-maestro-navy">{title}</p>
      <p className="mt-1 max-w-md text-xs leading-5 text-slate-500">{description}</p>
    </div>
  );
}
