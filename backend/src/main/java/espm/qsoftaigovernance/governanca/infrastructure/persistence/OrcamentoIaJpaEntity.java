package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(
        name = "ai_budgets",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_ai_budgets_period",
                columnNames = {"company_id", "cost_center", "budget_year", "budget_month"}
        )
)
public class OrcamentoIaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ai_budget_id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "cost_center", nullable = false, length = 100)
    private String centroCusto;

    @Column(name = "budget_year", nullable = false)
    private Integer ano;

    @Column(name = "budget_month", nullable = false)
    private Integer mes;

    @Column(name = "budget_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal valor;

    protected OrcamentoIaJpaEntity() {
    }

    public OrcamentoIaJpaEntity(String empresaId, String centroCusto, Integer ano, Integer mes, BigDecimal valor) {
        this.empresaId = empresaId;
        this.centroCusto = centroCusto;
        this.ano = ano;
        this.mes = mes;
        this.valor = valor;
    }

    public Long getId() {
        return id;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public String getCentroCusto() {
        return centroCusto;
    }

    public Integer getAno() {
        return ano;
    }

    public Integer getMes() {
        return mes;
    }

    public BigDecimal getValor() {
        return valor;
    }
}
