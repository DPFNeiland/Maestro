package espm.qsoftaigovernance.ingestao.application;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Contratos estruturais v1 dos 17 arquivos CSV previstos para o MVP. */
public enum TipoArquivoCsv {

    COMPANIES("companies.csv", campos(
            t("company_id"), t("company_name"), t("industry"), t("company_size"), i("employee_count")
    ), chaves("company_id")),
    DEPARTMENTS("departments.csv", campos(
            t("department_id"), t("company_id"), t("department_name")
    ), chaves("department_id")),
    EMPLOYEES("employees.csv", campos(
            t("employee_id"), t("company_id"), t("department_id"), t("job_role"), t("seniority"),
            d("hire_date"), o("cost_center", TipoCampo.TEXTO), b("active")
    ), chaves("employee_id")),
    AI_TOOLS("ai_tools.csv", campos(
            t("ai_tool_id"), t("tool_name"), t("provider"), t("tool_category"), t("licensing_type")
    ), chaves("ai_tool_id")),
    AI_MODELS("ai_models.csv", campos(
            t("model_id"), t("ai_tool_id"), t("model_name"), t("model_family"),
            o("input_price_usd_per_1k_tokens", TipoCampo.DECIMAL),
            o("output_price_usd_per_1k_tokens", TipoCampo.DECIMAL)
    ), chaves("model_id")),
    AI_USAGE_LOGS("ai_usage_logs.csv", campos(
            t("usage_id"), dh("timestamp"), t("employee_id"), t("company_id"), t("department_id"),
            t("ai_tool_id"), t("model_id"), t("application"), i("request_count"), i("input_tokens"),
            i("output_tokens"), o("latency_ms", TipoCampo.DECIMAL), t("request_status"),
            o("project_id", TipoCampo.TEXTO), o("cost_center", TipoCampo.TEXTO)
    ), chaves("usage_id")),
    AI_BILLING("ai_billing.csv", campos(
            t("billing_id"), t("company_id"), am("billing_month"), t("provider"), t("ai_tool_id"),
            o("model_id", TipoCampo.TEXTO), o("cost_center", TipoCampo.TEXTO), dec("usage_quantity"),
            dec("total_cost"), t("currency")
    ), chaves("billing_id")),
    AI_BUDGETS("ai_budgets.csv", campos(
            t("company_id"), t("cost_center"), i("year"), i("month"), dec("budget_amount")
    ), chaves("company_id", "cost_center", "year", "month")),
    AI_LICENSES("ai_licenses.csv", campos(
            t("company_id"), t("employee_id"), t("ai_tool_id"), t("license_type"), d("assigned_date"),
            o("expiration_date", TipoCampo.DATA), t("license_status")
    ), chaves("company_id", "employee_id", "ai_tool_id", "assigned_date")),
    TRAINING_RECORDS("training_records.csv", campos(
            t("training_id"), t("employee_id"), t("company_id"), t("course_name"), t("course_category"),
            d("enrollment_date"), o("completion_date", TipoCampo.DATA), t("completion_status"),
            o("score", TipoCampo.DECIMAL), dec("duration_hours")
    ), chaves("training_id")),
    APPROVED_AI_TOOLS("approved_ai_tools.csv", campos(
            t("company_id"), t("ai_tool_id"), t("approval_status"), d("approval_date"),
            o("allowed_departments", TipoCampo.TEXTO)
    ), chaves("company_id", "ai_tool_id")),
    SECURITY_EVENTS("security_events.csv", campos(
            t("event_id"), t("company_id"), t("employee_id"), dh("timestamp"), t("ai_tool_id"),
            t("event_type"), t("severity"), t("policy_id"), t("action_taken")
    ), chaves("event_id")),
    PROJECTS("projects.csv", campos(
            t("project_id"), t("company_id"), t("project_name"), t("project_type"), d("start_date"), t("status")
    ), chaves("project_id")),
    PULL_REQUESTS("pull_requests.csv", campos(
            t("pull_request_id"), t("project_id"), t("employee_id"), dh("created_at"),
            o("merged_at", TipoCampo.DATA_HORA), t("status"), i("files_changed"), i("additions"),
            i("deletions"), o("review_count", TipoCampo.DECIMAL)
    ), chaves("pull_request_id")),
    ISSUES("issues.csv", campos(
            t("issue_id"), t("project_id"), t("employee_id"), t("issue_type"), t("priority"),
            dh("created_at"), o("closed_at", TipoCampo.DATA_HORA), t("status")
    ), chaves("issue_id")),
    BUILDS("builds.csv", campos(
            t("build_id"), t("project_id"), dh("timestamp"), t("status"), i("duration"),
            i("tests_executed"), i("tests_failed")
    ), chaves("build_id")),
    DEPLOYMENTS("deployments.csv", campos(
            t("deployment_id"), t("project_id"), dh("timestamp"), t("environment"), t("status")
    ), chaves("deployment_id"));

    public static final String VERSAO_ATUAL = "v1";

    private final String nomeArquivo;
    private final Map<String, Campo> campos;
    private final List<String> chaves;

    TipoArquivoCsv(String nomeArquivo, Map<String, Campo> campos, List<String> chaves) {
        this.nomeArquivo = nomeArquivo;
        this.campos = campos;
        this.chaves = chaves;
    }

    public String nomeArquivo() {
        return nomeArquivo;
    }

    public Map<String, Campo> campos() {
        return campos;
    }

    public Set<String> colunas() {
        return campos.keySet();
    }

    public List<String> chaves() {
        return chaves;
    }

    public boolean possuiEmpresaNoArquivo() {
        return campos.containsKey("company_id");
    }

    public static Optional<TipoArquivoCsv> identificar(String nomeArquivo) {
        if (nomeArquivo == null) {
            return Optional.empty();
        }
        var normalizado = nomeArquivo.toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(tipo -> tipo.nomeArquivo.equals(normalizado)).findFirst();
    }

    private static Map<String, Campo> campos(Campo... campos) {
        var resultado = new LinkedHashMap<String, Campo>();
        for (var campo : campos) {
            resultado.put(campo.nome(), campo);
        }
        return Collections.unmodifiableMap(resultado);
    }

    private static List<String> chaves(String... nomes) {
        return List.of(nomes);
    }

    private static Campo t(String nome) {
        return new Campo(nome, TipoCampo.TEXTO, true);
    }

    private static Campo i(String nome) {
        return new Campo(nome, TipoCampo.INTEIRO, true);
    }

    private static Campo dec(String nome) {
        return new Campo(nome, TipoCampo.DECIMAL, true);
    }

    private static Campo d(String nome) {
        return new Campo(nome, TipoCampo.DATA, true);
    }

    private static Campo dh(String nome) {
        return new Campo(nome, TipoCampo.DATA_HORA, true);
    }

    private static Campo am(String nome) {
        return new Campo(nome, TipoCampo.ANO_MES, true);
    }

    private static Campo b(String nome) {
        return new Campo(nome, TipoCampo.BOOLEANO, true);
    }

    private static Campo o(String nome, TipoCampo tipo) {
        return new Campo(nome, tipo, false);
    }

    public record Campo(String nome, TipoCampo tipo, boolean obrigatorio) {
    }

    public enum TipoCampo {
        TEXTO,
        INTEIRO,
        DECIMAL,
        DATA,
        DATA_HORA,
        ANO_MES,
        BOOLEANO
    }
}
