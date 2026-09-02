package espm.qsoftaigovernance.metricas.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pull_requests")
public class PullRequestJpaEntity {

    @Id
    @Column(name = "pull_request_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "project_id", nullable = false, updatable = false, length = 64)
    private String projetoId;

    @Column(name = "employee_id", nullable = false, updatable = false, length = 64)
    private String colaboradorId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime criadaEm;

    @Column(name = "merged_at")
    private LocalDateTime integradaEm;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "files_changed", nullable = false)
    private Integer arquivosAlterados;

    @Column(name = "additions", nullable = false)
    private Integer adicoes;

    @Column(name = "deletions", nullable = false)
    private Integer remocoes;

    @Column(name = "review_count", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidadeRevisoes;

    protected PullRequestJpaEntity() {
    }

    public PullRequestJpaEntity(
            String id,
            String empresaId,
            String projetoId,
            String colaboradorId,
            LocalDateTime criadaEm,
            LocalDateTime integradaEm,
            String status,
            Integer arquivosAlterados,
            Integer adicoes,
            Integer remocoes,
            BigDecimal quantidadeRevisoes
    ) {
        this.id = id;
        this.empresaId = empresaId;
        this.projetoId = projetoId;
        this.colaboradorId = colaboradorId;
        this.criadaEm = criadaEm;
        this.integradaEm = integradaEm;
        this.status = status;
        this.arquivosAlterados = arquivosAlterados;
        this.adicoes = adicoes;
        this.remocoes = remocoes;
        this.quantidadeRevisoes = quantidadeRevisoes;
    }

    public String getId() {
        return id;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public String getProjetoId() {
        return projetoId;
    }

    public String getColaboradorId() {
        return colaboradorId;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public LocalDateTime getIntegradaEm() {
        return integradaEm;
    }

    public String getStatus() {
        return status;
    }

    public Integer getArquivosAlterados() {
        return arquivosAlterados;
    }

    public Integer getAdicoes() {
        return adicoes;
    }

    public Integer getRemocoes() {
        return remocoes;
    }

    public BigDecimal getQuantidadeRevisoes() {
        return quantidadeRevisoes;
    }
}
