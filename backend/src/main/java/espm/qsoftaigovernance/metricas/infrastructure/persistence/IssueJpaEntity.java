package espm.qsoftaigovernance.metricas.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "issues")
public class IssueJpaEntity {

    @Id
    @Column(name = "issue_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "project_id", nullable = false, updatable = false, length = 64)
    private String projetoId;

    @Column(name = "employee_id", nullable = false, updatable = false, length = 64)
    private String colaboradorId;

    @Column(name = "issue_type", nullable = false, length = 80)
    private String tipo;

    @Column(name = "priority", nullable = false, length = 50)
    private String prioridade;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime criadaEm;

    @Column(name = "closed_at")
    private LocalDateTime fechadaEm;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    protected IssueJpaEntity() {
    }

    public IssueJpaEntity(
            String id,
            String empresaId,
            String projetoId,
            String colaboradorId,
            String tipo,
            String prioridade,
            LocalDateTime criadaEm,
            LocalDateTime fechadaEm,
            String status
    ) {
        this.id = id;
        this.empresaId = empresaId;
        this.projetoId = projetoId;
        this.colaboradorId = colaboradorId;
        this.tipo = tipo;
        this.prioridade = prioridade;
        this.criadaEm = criadaEm;
        this.fechadaEm = fechadaEm;
        this.status = status;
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

    public String getTipo() {
        return tipo;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public LocalDateTime getFechadaEm() {
        return fechadaEm;
    }

    public String getStatus() {
        return status;
    }
}
