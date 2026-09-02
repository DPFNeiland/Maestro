package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_usage_logs")
public class RegistroUsoIaJpaEntity {

    @Id
    @Column(name = "usage_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "occurred_at", nullable = false)
    @JdbcTypeCode(SqlTypes.LOCAL_DATE_TIME)
    private LocalDateTime ocorridoEm;

    @Column(name = "employee_id", nullable = false, updatable = false, length = 64)
    private String colaboradorId;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "department_id", nullable = false, updatable = false, length = 64)
    private String departamentoId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ai_tool_id", nullable = false, updatable = false)
    private FerramentaIaJpaEntity ferramenta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false, updatable = false)
    private ModeloIaJpaEntity modelo;

    @Column(name = "application", nullable = false, length = 150)
    private String aplicacao;

    @Column(name = "request_count", nullable = false)
    private Integer quantidadeRequisicoes;

    @Column(name = "input_tokens", nullable = false)
    private Long tokensEntrada;

    @Column(name = "output_tokens", nullable = false)
    private Long tokensSaida;

    @Column(name = "latency_ms", precision = 12, scale = 3)
    private BigDecimal latenciaMs;

    @Column(name = "request_status", nullable = false, length = 50)
    private String status;

    @Column(name = "project_id", updatable = false, length = 64)
    private String projetoId;

    @Column(name = "cost_center", length = 100)
    private String centroCusto;

    protected RegistroUsoIaJpaEntity() {
    }

    public RegistroUsoIaJpaEntity(
            String id,
            LocalDateTime ocorridoEm,
            String colaboradorId,
            String empresaId,
            String departamentoId,
            FerramentaIaJpaEntity ferramenta,
            ModeloIaJpaEntity modelo,
            String aplicacao,
            Integer quantidadeRequisicoes,
            Long tokensEntrada,
            Long tokensSaida,
            BigDecimal latenciaMs,
            String status,
            String projetoId,
            String centroCusto
    ) {
        this.id = id;
        this.ocorridoEm = ocorridoEm;
        this.colaboradorId = colaboradorId;
        this.empresaId = empresaId;
        this.departamentoId = departamentoId;
        this.ferramenta = ferramenta;
        this.modelo = modelo;
        this.aplicacao = aplicacao;
        this.quantidadeRequisicoes = quantidadeRequisicoes;
        this.tokensEntrada = tokensEntrada;
        this.tokensSaida = tokensSaida;
        this.latenciaMs = latenciaMs;
        this.status = status;
        this.projetoId = projetoId;
        this.centroCusto = centroCusto;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getOcorridoEm() {
        return ocorridoEm;
    }

    public String getColaboradorId() {
        return colaboradorId;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public String getDepartamentoId() {
        return departamentoId;
    }

    public FerramentaIaJpaEntity getFerramenta() {
        return ferramenta;
    }

    public ModeloIaJpaEntity getModelo() {
        return modelo;
    }

    public String getAplicacao() {
        return aplicacao;
    }

    public Integer getQuantidadeRequisicoes() {
        return quantidadeRequisicoes;
    }

    public Long getTokensEntrada() {
        return tokensEntrada;
    }

    public Long getTokensSaida() {
        return tokensSaida;
    }

    public BigDecimal getLatenciaMs() {
        return latenciaMs;
    }

    public String getStatus() {
        return status;
    }

    public String getProjetoId() {
        return projetoId;
    }

    public String getCentroCusto() {
        return centroCusto;
    }
}
