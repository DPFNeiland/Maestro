import {
  Activity, BarChart3, BrainCircuit, CircleDollarSign, Gauge, LineChart,
  ListChecks, Scale, ShieldAlert, Sparkles, TrendingUp, UsersRound,
} from 'lucide-react';
import { AnalysisSection, EmptyAnalysisState } from '../../components/analytics/AnalysisSection';
import { AnalyticsFilters } from '../../components/analytics/AnalyticsFilters';
import { MetricCard } from '../../components/analytics/MetricCard';
import { AppShell } from '../../components/layout/AppShell';
import { useAuthStore } from '../../store/authStore';

const metrics = [
  { title: 'AI Maturity Score', description: 'Maturidade corporativa nas oito dimensões definidas para o uso de IA.', icon: BrainCircuit, tone: 'teal' as const },
  { title: 'Adoção de IA', description: 'Participação dos colaboradores ativos que utilizaram IA no período.', icon: UsersRound, tone: 'blue' as const },
  { title: 'Uso no período', description: 'Volume de solicitações realizadas, com tokens como informação complementar.', icon: Activity, tone: 'violet' as const },
  { title: 'Custo total de IA', description: 'Faturamento, licenças e consumo mensurável, sem dupla contagem.', icon: CircleDollarSign, tone: 'amber' as const },
  { title: 'ROI estimado', description: 'Retorno estimado somente para equipes elegíveis e com dados suficientes.', icon: TrendingUp, tone: 'emerald' as const },
  { title: 'Eventos de risco', description: 'Ocorrências de segurança e governança, organizadas por severidade.', icon: ShieldAlert, tone: 'rose' as const },
];

export function AdminDashboard() {
  const user = useAuthStore((state) => state.user);

  if (!user) return null;

  return (
    <AppShell user={user}>
      <section className="mx-auto max-w-[1600px] pb-8">
        <header className="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
          <div>
            <p className="text-sm font-semibold text-maestro-teal">Análises</p>
            <h1 className="mt-1 font-poppins text-3xl font-semibold tracking-tight text-maestro-navy">Visão geral</h1>
            <p className="mt-2 max-w-3xl text-sm leading-6 text-slate-500">Acompanhe a maturidade, adoção, custos, retorno e riscos do uso de inteligência artificial na organização.</p>
          </div>
          <div className="flex items-center gap-2 text-xs text-slate-400">
            <span className="h-2 w-2 rounded-full bg-slate-300" />
            Atualização disponível após a integração dos dados
          </div>
        </header>

        <div className="mt-7"><AnalyticsFilters /></div>

        <div className="mt-5 grid gap-4 sm:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-6">
          {metrics.map((metric) => <MetricCard key={metric.title} {...metric} />)}
        </div>

        <div className="mt-5 grid gap-5 xl:grid-cols-3">
          <AnalysisSection title="Evolução de adoção, uso e custos" description="Série temporal do período selecionado, com comparação ao período anterior." className="xl:col-span-2">
            <EmptyAnalysisState title="Evolução temporal ainda não disponível" description="O gráfico será preenchido pela consulta analítica, sem valores simulados." icon={LineChart} />
          </AnalysisSection>
          <AnalysisSection title="Maturidade por dimensão" description="AI Literacy, governança, uso responsável, produtividade, FinOps, segurança, colaboração e competências.">
            <EmptyAnalysisState title="Dimensões ainda não calculadas" description="As pontuações e seus pesos serão exibidos depois da definição do cálculo." icon={Gauge} />
          </AnalysisSection>
        </div>

        <div className="mt-5">
          <AnalysisSection title="Comparação entre departamentos" description="Visão comparativa de maturidade, adoção, custo, produtividade, riscos e confiança dos dados.">
            <EmptyAnalysisState title="Comparação ainda não disponível" description="Departamentos sem utilização também aparecerão quando os indicadores estiverem conectados." icon={BarChart3} compact />
          </AnalysisSection>
        </div>

        <div className="mt-5 grid gap-5 xl:grid-cols-2">
          <AnalysisSection title="Produtividade" description="Indicadores de entregas de software e sua variação entre períodos.">
            <EmptyAnalysisState title="Produtividade ainda não calculada" description="Pull requests, issues, builds e deployments serão apresentados apenas para equipes elegíveis." icon={ListChecks} compact />
          </AnalysisSection>
          <AnalysisSection title="Governança e segurança" description="Riscos, ferramentas não aprovadas, bloqueios, orçamentos e licenças que exigem atenção.">
            <EmptyAnalysisState title="Eventos ainda não consolidados" description="As ocorrências serão agrupadas por severidade, impacto e ação recomendada." icon={Scale} compact />
          </AnalysisSection>
        </div>

        <div className="mt-5 grid gap-5 xl:grid-cols-2">
          <AnalysisSection title="Pontos de atenção" description="Recomendações objetivas geradas a partir das variações e situações encontradas.">
            <EmptyAnalysisState title="Nenhum ponto analisado" description="Os destaques aparecerão somente depois do processamento dos dados reais." icon={Sparkles} compact />
          </AnalysisSection>
          <AnalysisSection title="Cobertura e qualidade dos dados" description="Completude, atualização, abrangência e confiança dos indicadores exibidos.">
            <EmptyAnalysisState title="Cobertura ainda não avaliada" description="Ausência de informação será sinalizada explicitamente e não será convertida em zero." icon={ShieldAlert} compact />
          </AnalysisSection>
        </div>
      </section>
    </AppShell>
  );
}
