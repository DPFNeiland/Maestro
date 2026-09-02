package espm.qsoftaigovernance.metricas.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "deployments")
public class DeploymentJpaEntity {

    @Id
    @Column(name = "deployment_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "project_id", nullable = false, updatable = false, length = 64)
    private String projetoId;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime ocorridoEm;

    @Column(name = "environment", nullable = false, length = 80)
    private String ambiente;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    protected DeploymentJpaEntity() {
    }

    public DeploymentJpaEntity(
            String id,
            String empresaId,
            String projetoId,
            LocalDateTime ocorridoEm,
            String ambiente,
            String status
    ) {
        this.id = id;
        this.empresaId = empresaId;
        this.projetoId = projetoId;
        this.ocorridoEm = ocorridoEm;
        this.ambiente = ambiente;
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

    public LocalDateTime getOcorridoEm() {
        return ocorridoEm;
    }

    public String getAmbiente() {
        return ambiente;
    }

    public String getStatus() {
        return status;
    }
}
