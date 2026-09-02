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

import java.time.LocalDate;

@Entity
@Table(
        name = "approved_ai_tools",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_approved_ai_tools_company_tool",
                        columnNames = {"company_id", "ai_tool_id"}
                ),
                @UniqueConstraint(
                        name = "uk_approved_ai_tools_tenant_id",
                        columnNames = {"approved_ai_tool_id", "company_id"}
                )
        }
)
public class FerramentaIaAprovadaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "approved_ai_tool_id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ai_tool_id", nullable = false, updatable = false)
    private FerramentaIaJpaEntity ferramenta;

    @Column(name = "approval_status", nullable = false, length = 50)
    private String statusAprovacao;

    @Column(name = "approval_date", nullable = false)
    private LocalDate dataAprovacao;

    protected FerramentaIaAprovadaJpaEntity() {
    }

    public FerramentaIaAprovadaJpaEntity(
            String empresaId,
            FerramentaIaJpaEntity ferramenta,
            String statusAprovacao,
            LocalDate dataAprovacao
    ) {
        this.empresaId = empresaId;
        this.ferramenta = ferramenta;
        this.statusAprovacao = statusAprovacao;
        this.dataAprovacao = dataAprovacao;
    }

    public Long getId() {
        return id;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public FerramentaIaJpaEntity getFerramenta() {
        return ferramenta;
    }

    public String getStatusAprovacao() {
        return statusAprovacao;
    }

    public LocalDate getDataAprovacao() {
        return dataAprovacao;
    }
}
