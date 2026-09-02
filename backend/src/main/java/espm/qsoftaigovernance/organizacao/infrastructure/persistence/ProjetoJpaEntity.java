package espm.qsoftaigovernance.organizacao.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;

@Entity
@Table(
        name = "projects",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_projects_tenant_id",
                columnNames = {"company_id", "project_id"}
        )
)
public class ProjetoJpaEntity {

    @Id
    @Column(name = "project_id", nullable = false, updatable = false, length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false, updatable = false)
    private EmpresaJpaEntity empresa;

    @Column(name = "project_name", nullable = false, length = 200)
    private String nome;

    @Column(name = "project_type", nullable = false, length = 80)
    private String tipo;

    @Column(name = "start_date", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    protected ProjetoJpaEntity() {
    }

    public ProjetoJpaEntity(
            String id,
            EmpresaJpaEntity empresa,
            String nome,
            String tipo,
            LocalDate dataInicio,
            String status
    ) {
        this.id = id;
        this.empresa = empresa;
        this.nome = nome;
        this.tipo = tipo;
        this.dataInicio = dataInicio;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public EmpresaJpaEntity getEmpresa() {
        return empresa;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public String getStatus() {
        return status;
    }
}
