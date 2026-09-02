package espm.qsoftaigovernance.metricas.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "builds")
public class BuildJpaEntity {

    @Id
    @Column(name = "build_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "project_id", nullable = false, updatable = false, length = 64)
    private String projetoId;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime ocorridoEm;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "duration_seconds", nullable = false)
    private Integer duracaoSegundos;

    @Column(name = "tests_executed", nullable = false)
    private Integer testesExecutados;

    @Column(name = "tests_failed", nullable = false)
    private Integer testesComFalha;

    protected BuildJpaEntity() {
    }

    public BuildJpaEntity(
            String id,
            String empresaId,
            String projetoId,
            LocalDateTime ocorridoEm,
            String status,
            Integer duracaoSegundos,
            Integer testesExecutados,
            Integer testesComFalha
    ) {
        this.id = id;
        this.empresaId = empresaId;
        this.projetoId = projetoId;
        this.ocorridoEm = ocorridoEm;
        this.status = status;
        this.duracaoSegundos = duracaoSegundos;
        this.testesExecutados = testesExecutados;
        this.testesComFalha = testesComFalha;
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

    public String getStatus() {
        return status;
    }

    public Integer getDuracaoSegundos() {
        return duracaoSegundos;
    }

    public Integer getTestesExecutados() {
        return testesExecutados;
    }

    public Integer getTestesComFalha() {
        return testesComFalha;
    }
}
