package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "ai_tools",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_ai_tools_provider_name",
                columnNames = {"provider", "tool_name"}
        )
)
public class FerramentaIaJpaEntity {

    @Id
    @Column(name = "ai_tool_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "tool_name", nullable = false, length = 150)
    private String nome;

    @Column(name = "provider", nullable = false, length = 100)
    private String provedor;

    @Column(name = "tool_category", nullable = false, length = 100)
    private String categoria;

    @Column(name = "licensing_type", nullable = false, length = 100)
    private String tipoLicenciamento;

    protected FerramentaIaJpaEntity() {
    }

    public FerramentaIaJpaEntity(
            String id,
            String nome,
            String provedor,
            String categoria,
            String tipoLicenciamento
    ) {
        this.id = id;
        this.nome = nome;
        this.provedor = provedor;
        this.categoria = categoria;
        this.tipoLicenciamento = tipoLicenciamento;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getProvedor() {
        return provedor;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getTipoLicenciamento() {
        return tipoLicenciamento;
    }
}
