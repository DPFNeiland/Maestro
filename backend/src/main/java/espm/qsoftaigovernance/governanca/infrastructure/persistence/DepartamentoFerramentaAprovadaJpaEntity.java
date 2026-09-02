package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "approved_ai_tool_departments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_approved_departments",
                columnNames = {"approved_ai_tool_id", "department_id"}
        )
)
public class DepartamentoFerramentaAprovadaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "approved_ai_tool_department_id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "approved_ai_tool_id", nullable = false, updatable = false)
    private FerramentaIaAprovadaJpaEntity aprovacao;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "department_id", nullable = false, updatable = false, length = 64)
    private String departamentoId;

    protected DepartamentoFerramentaAprovadaJpaEntity() {
    }

    public DepartamentoFerramentaAprovadaJpaEntity(
            FerramentaIaAprovadaJpaEntity aprovacao,
            String empresaId,
            String departamentoId
    ) {
        this.aprovacao = aprovacao;
        this.empresaId = empresaId;
        this.departamentoId = departamentoId;
    }

    public Long getId() {
        return id;
    }

    public FerramentaIaAprovadaJpaEntity getAprovacao() {
        return aprovacao;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public String getDepartamentoId() {
        return departamentoId;
    }
}
