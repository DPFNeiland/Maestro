package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;

@Entity
@Table(
        name = "ai_models",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_ai_models_tool_id", columnNames = {"ai_tool_id", "model_id"}),
                @UniqueConstraint(name = "uk_ai_models_tool_name", columnNames = {"ai_tool_id", "model_name"})
        }
)
public class ModeloIaJpaEntity {

    @Id
    @Column(name = "model_id", nullable = false, updatable = false, length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ai_tool_id", nullable = false, updatable = false)
    private FerramentaIaJpaEntity ferramenta;

    @Column(name = "model_name", nullable = false, length = 150)
    private String nome;

    @Column(name = "model_family", nullable = false, length = 100)
    private String familia;

    @Column(name = "input_price_usd_per_1k_tokens", precision = 19, scale = 8)
    private BigDecimal precoEntradaUsdPorMilTokens;

    @Column(name = "output_price_usd_per_1k_tokens", precision = 19, scale = 8)
    private BigDecimal precoSaidaUsdPorMilTokens;

    protected ModeloIaJpaEntity() {
    }

    public ModeloIaJpaEntity(
            String id,
            FerramentaIaJpaEntity ferramenta,
            String nome,
            String familia,
            BigDecimal precoEntradaUsdPorMilTokens,
            BigDecimal precoSaidaUsdPorMilTokens
    ) {
        this.id = id;
        this.ferramenta = ferramenta;
        this.nome = nome;
        this.familia = familia;
        this.precoEntradaUsdPorMilTokens = precoEntradaUsdPorMilTokens;
        this.precoSaidaUsdPorMilTokens = precoSaidaUsdPorMilTokens;
    }

    public String getId() {
        return id;
    }

    public FerramentaIaJpaEntity getFerramenta() {
        return ferramenta;
    }

    public String getNome() {
        return nome;
    }

    public String getFamilia() {
        return familia;
    }

    public BigDecimal getPrecoEntradaUsdPorMilTokens() {
        return precoEntradaUsdPorMilTokens;
    }

    public BigDecimal getPrecoSaidaUsdPorMilTokens() {
        return precoSaidaUsdPorMilTokens;
    }
}
