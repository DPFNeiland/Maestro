import { CalendarDays, ChevronDown, Filter, Info, RotateCcw } from 'lucide-react';

const filters = [
  { label: 'Empresa', value: 'Todas as empresas' },
  { label: 'Departamento', value: 'Todos os departamentos' },
  { label: 'Cargo', value: 'Todos os cargos' },
  { label: 'Senioridade', value: 'Todas as senioridades' },
  { label: 'Ferramenta', value: 'Todas as ferramentas' },
  { label: 'Colaborador', value: 'Todos os colaboradores' },
];

export function AnalyticsFilters() {
  return (
    <section aria-labelledby="analytics-filters-title" className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm sm:p-5">
      <div className="flex flex-col gap-4 xl:flex-row xl:items-center xl:justify-between">
        <div className="flex items-center gap-3">
          <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-maestro-teal/10 text-maestro-teal">
            <Filter size={19} aria-hidden="true" />
          </span>
          <div>
            <h2 id="analytics-filters-title" className="text-sm font-semibold text-maestro-navy">Filtros da análise</h2>
            <p className="mt-0.5 text-xs text-slate-500">Os filtros serão aplicados a todos os indicadores da página.</p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <button type="button" disabled className="inline-flex h-10 cursor-not-allowed items-center gap-2 rounded-lg border border-slate-200 bg-slate-50 px-3 text-xs font-semibold text-slate-500">
            <CalendarDays size={16} aria-hidden="true" /> Últimos 30 dias <ChevronDown size={15} aria-hidden="true" />
          </button>
          <button type="button" disabled className="inline-flex h-10 cursor-not-allowed items-center gap-2 rounded-lg border border-slate-200 bg-slate-50 px-3 text-xs font-semibold text-slate-500">
            Comparar com período anterior <ChevronDown size={15} aria-hidden="true" />
          </button>
          <button type="button" disabled className="inline-flex h-10 cursor-not-allowed items-center gap-2 rounded-lg px-3 text-xs font-semibold text-slate-400">
            <RotateCcw size={15} aria-hidden="true" /> Limpar
          </button>
        </div>
      </div>

      <div className="mt-5 grid gap-3 sm:grid-cols-2 lg:grid-cols-3 2xl:grid-cols-6">
        {filters.map((filter) => (
          <button key={filter.label} type="button" disabled className="flex min-h-16 cursor-not-allowed items-center justify-between rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-left">
            <span className="min-w-0">
              <span className="block text-[11px] font-semibold uppercase tracking-wide text-slate-400">{filter.label}</span>
              <span className="mt-1 block truncate text-xs font-medium text-slate-600">{filter.value}</span>
            </span>
            <ChevronDown className="shrink-0 text-slate-400" size={16} aria-hidden="true" />
          </button>
        ))}
      </div>

      <p className="mt-4 flex items-start gap-2 rounded-lg bg-sky-50 px-3 py-2 text-xs leading-5 text-sky-800">
        <Info className="mt-0.5 shrink-0" size={15} aria-hidden="true" />
        Os controles serão habilitados quando a consulta de indicadores estiver conectada ao banco de dados.
      </p>
    </section>
  );
}
