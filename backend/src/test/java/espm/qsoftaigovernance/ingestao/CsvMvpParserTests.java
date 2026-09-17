package espm.qsoftaigovernance.ingestao;

import espm.qsoftaigovernance.governanca.application.ValidarConsumoIaUseCase;
import espm.qsoftaigovernance.ingestao.application.ImportacaoException;
import espm.qsoftaigovernance.ingestao.application.TipoArquivoCsv;
import espm.qsoftaigovernance.ingestao.infrastructure.CsvMvpParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class CsvMvpParserTests {

    private static final String EMPRESA = "TENANT-1";
    private final CsvMvpParser parser = new CsvMvpParser(mock(ValidarConsumoIaUseCase.class));

    @ParameterizedTest(name = "reconhece {0} como {1}")
    @MethodSource("arquivosValidos")
    void reconheceEValidaCadaUmDosDezesseteTipos(
            String nomeArquivo,
            TipoArquivoCsv tipo,
            String cabecalho,
            String linha
    ) {
        var resultado = parser.analisar(
                nomeArquivo,
                (cabecalho + "\n" + linha + "\n").getBytes(StandardCharsets.UTF_8),
                EMPRESA
        );

        assertThat(resultado.tipo()).isEqualTo(tipo);
        assertThat(resultado.versao()).isEqualTo("v1");
        assertThat(resultado.linhas()).singleElement().satisfies(registro -> {
            assertThat(registro.valida()).isTrue();
            assertThat(registro.erro()).isNull();
            assertThat(registro.registro()).containsKeys(tipo.colunas().toArray(String[]::new));
        });
    }

    @Test
    void rejeitaTipoDesconhecidoComMotivoExplicito() {
        assertThatThrownBy(() -> parser.analisar(
                "clientes.csv", "id,nome\n1,Cliente\n".getBytes(StandardCharsets.UTF_8), EMPRESA
        )).isInstanceOfSatisfying(ImportacaoException.class, erro -> {
            assertThat(erro.tipo()).isEqualTo(ImportacaoException.Tipo.TIPO_ARQUIVO_DESCONHECIDO);
            assertThat(erro.getMessage()).contains("não é reconhecido");
        });
    }

    @Test
    void rejeitaEsquemaIncompativelAntesDeProduzirLinhas() {
        assertThatThrownBy(() -> parser.analisar(
                "employees.csv",
                "company_id,company_name\nTENANT-1,Empresa\n".getBytes(StandardCharsets.UTF_8),
                EMPRESA
        )).isInstanceOfSatisfying(ImportacaoException.class, erro -> {
            assertThat(erro.tipo()).isEqualTo(ImportacaoException.Tipo.ESQUEMA_INVALIDO);
            assertThat(erro.getMessage()).contains("versão v1", "employees.csv");
        });
    }

    private static Stream<Arguments> arquivosValidos() {
        return Stream.of(
                arquivo("companies.csv", TipoArquivoCsv.COMPANIES,
                        "company_id,company_name,industry,company_size,employee_count",
                        "TENANT-1,Empresa,Tecnologia,Pequena,10"),
                arquivo("departments.csv", TipoArquivoCsv.DEPARTMENTS,
                        "department_id,company_id,department_name",
                        "D1,TENANT-1,Engenharia"),
                arquivo("employees.csv", TipoArquivoCsv.EMPLOYEES,
                        "employee_id,company_id,department_id,job_role,seniority,hire_date,cost_center,active",
                        "E1,TENANT-1,D1,Desenvolvedor,Pleno,2026-01-01,CC-1,true"),
                arquivo("ai_tools.csv", TipoArquivoCsv.AI_TOOLS,
                        "ai_tool_id,tool_name,provider,tool_category,licensing_type",
                        "T1,Ferramenta,Provedor,Assistente,Consumo"),
                arquivo("ai_models.csv", TipoArquivoCsv.AI_MODELS,
                        "model_id,ai_tool_id,model_name,model_family,input_price_usd_per_1k_tokens,output_price_usd_per_1k_tokens",
                        "M1,T1,Modelo,GPT,0.01,0.02"),
                arquivo("ai_usage_logs.csv", TipoArquivoCsv.AI_USAGE_LOGS,
                        "usage_id,timestamp,employee_id,company_id,department_id,ai_tool_id,model_id,application,request_count,input_tokens,output_tokens,latency_ms,request_status,project_id,cost_center",
                        "U1,2026-01-01 10:00:00,E1,TENANT-1,D1,T1,M1,Aplicacao,1,2,3,4.5,success,,CC-1"),
                arquivo("ai_billing.csv", TipoArquivoCsv.AI_BILLING,
                        "billing_id,company_id,billing_month,provider,ai_tool_id,model_id,cost_center,usage_quantity,total_cost,currency",
                        "B1,TENANT-1,2026-01,Provedor,T1,M1,CC-1,100,20.5,USD"),
                arquivo("ai_budgets.csv", TipoArquivoCsv.AI_BUDGETS,
                        "company_id,cost_center,year,month,budget_amount",
                        "TENANT-1,CC-1,2026,1,1000"),
                arquivo("ai_licenses.csv", TipoArquivoCsv.AI_LICENSES,
                        "company_id,employee_id,ai_tool_id,license_type,assigned_date,expiration_date,license_status",
                        "TENANT-1,E1,T1,Enterprise,2026-01-01,,Ativa"),
                arquivo("training_records.csv", TipoArquivoCsv.TRAINING_RECORDS,
                        "training_id,employee_id,company_id,course_name,course_category,enrollment_date,completion_date,completion_status,score,duration_hours",
                        "TR1,E1,TENANT-1,Curso,IA,2026-01-01,,Em Andamento,,10.5"),
                arquivo("approved_ai_tools.csv", TipoArquivoCsv.APPROVED_AI_TOOLS,
                        "company_id,ai_tool_id,approval_status,approval_date,allowed_departments",
                        "TENANT-1,T1,Aprovado,2026-01-01,D1"),
                arquivo("security_events.csv", TipoArquivoCsv.SECURITY_EVENTS,
                        "event_id,company_id,employee_id,timestamp,ai_tool_id,event_type,severity,policy_id,action_taken",
                        "S1,TENANT-1,E1,2026-01-01 10:00:00,T1,Bloqueio,Alta,P1,Bloqueado"),
                arquivo("projects.csv", TipoArquivoCsv.PROJECTS,
                        "project_id,company_id,project_name,project_type,start_date,status",
                        "P1,TENANT-1,Projeto,Cliente,2026-01-01,Ativo"),
                arquivo("pull_requests.csv", TipoArquivoCsv.PULL_REQUESTS,
                        "pull_request_id,project_id,employee_id,created_at,merged_at,status,files_changed,additions,deletions,review_count",
                        "PR1,P1,E1,2026-01-01 10:00:00,,Aberto,1,2,3,"),
                arquivo("issues.csv", TipoArquivoCsv.ISSUES,
                        "issue_id,project_id,employee_id,issue_type,priority,created_at,closed_at,status",
                        "I1,P1,E1,Bug,Alta,2026-01-01 10:00:00,,Aberto"),
                arquivo("builds.csv", TipoArquivoCsv.BUILDS,
                        "build_id,project_id,timestamp,status,duration,tests_executed,tests_failed",
                        "BU1,P1,2026-01-01 10:00:00,Sucesso,10,5,0"),
                arquivo("deployments.csv", TipoArquivoCsv.DEPLOYMENTS,
                        "deployment_id,project_id,timestamp,environment,status",
                        "DEP1,P1,2026-01-01 10:00:00,Producao,Sucesso")
        );
    }

    private static Arguments arquivo(
            String nome,
            TipoArquivoCsv tipo,
            String cabecalho,
            String linha
    ) {
        return Arguments.of(nome, tipo, cabecalho, linha);
    }
}
