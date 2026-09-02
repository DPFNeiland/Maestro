package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ai_billing")
public class FaturamentoIaJpaEntity {

    @Id
    @Column(name = "billing_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "billing_month", nullable = false)
    private LocalDate mesReferencia;

    @Column(name = "provider", nullable = false, length = 100)
    private String provedor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ai_tool_id", nullable = false, updatable = false)
    private FerramentaIaJpaEntity ferramenta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id", updatable = false)
    private ModeloIaJpaEntity modelo;

    @Column(name = "cost_center", length = 100)
    private String centroCusto;

    @Column(name = "usage_quantity", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantidadeUso;

    @Column(name = "total_cost", nullable = false, precision = 19, scale = 4)
    private BigDecimal custoTotal;

    @Column(name = "currency", nullable = false, length = 3)
    private String moeda;

    protected FaturamentoIaJpaEntity() {
    }

    public FaturamentoIaJpaEntity(
            String id,
            String empresaId,
            LocalDate mesReferencia,
            String provedor,
            FerramentaIaJpaEntity ferramenta,
            ModeloIaJpaEntity modelo,
            String centroCusto,
            BigDecimal quantidadeUso,
            BigDecimal custoTotal,
            String moeda
    ) {
        this.id = id;
        this.empresaId = empresaId;
        this.mesReferencia = mesReferencia;
        this.provedor = provedor;
        this.ferramenta = ferramenta;
        this.modelo = modelo;
        this.centroCusto = centroCusto;
        this.quantidadeUso = quantidadeUso;
        this.custoTotal = custoTotal;
        this.moeda = moeda;
    }

    public String getId() {
        return id;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public LocalDate getMesReferencia() {
        return mesReferencia;
    }

    public String getProvedor() {
        return provedor;
    }

    public FerramentaIaJpaEntity getFerramenta() {
        return ferramenta;
    }

    public ModeloIaJpaEntity getModelo() {
        return modelo;
    }

    public String getCentroCusto() {
        return centroCusto;
    }

    public BigDecimal getQuantidadeUso() {
        return quantidadeUso;
    }

    public BigDecimal getCustoTotal() {
        return custoTotal;
    }

    public String getMoeda() {
        return moeda;
    }
}
