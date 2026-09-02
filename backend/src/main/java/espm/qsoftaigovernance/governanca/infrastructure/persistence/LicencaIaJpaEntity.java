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
        name = "ai_licenses",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_ai_licenses_assignment",
                columnNames = {"company_id", "employee_id", "ai_tool_id", "assigned_date"}
        )
)
public class LicencaIaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ai_license_id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "employee_id", nullable = false, updatable = false, length = 64)
    private String colaboradorId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ai_tool_id", nullable = false, updatable = false)
    private FerramentaIaJpaEntity ferramenta;

    @Column(name = "license_type", nullable = false, length = 80)
    private String tipo;

    @Column(name = "assigned_date", nullable = false)
    private LocalDate dataAtribuicao;

    @Column(name = "expiration_date")
    private LocalDate dataExpiracao;

    @Column(name = "license_status", nullable = false, length = 50)
    private String status;

    protected LicencaIaJpaEntity() {
    }

    public LicencaIaJpaEntity(
            String empresaId,
            String colaboradorId,
            FerramentaIaJpaEntity ferramenta,
            String tipo,
            LocalDate dataAtribuicao,
            LocalDate dataExpiracao,
            String status
    ) {
        this.empresaId = empresaId;
        this.colaboradorId = colaboradorId;
        this.ferramenta = ferramenta;
        this.tipo = tipo;
        this.dataAtribuicao = dataAtribuicao;
        this.dataExpiracao = dataExpiracao;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public String getColaboradorId() {
        return colaboradorId;
    }

    public FerramentaIaJpaEntity getFerramenta() {
        return ferramenta;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDate getDataAtribuicao() {
        return dataAtribuicao;
    }

    public LocalDate getDataExpiracao() {
        return dataExpiracao;
    }

    public String getStatus() {
        return status;
    }
}
