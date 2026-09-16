package espm.qsoftaigovernance.organizacao.infrastructure.persistence;

import espm.qsoftaigovernance.organizacao.domain.NormalizacaoNomeOrganizacional;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "departments",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_departments_tenant_id", columnNames = {"company_id", "department_id"}),
                @UniqueConstraint(name = "uk_departments_company_name", columnNames = {"company_id", "department_name"}),
                @UniqueConstraint(
                        name = "uk_departments_company_name_normalized",
                        columnNames = {"company_id", "department_name_normalized"}
                )
        }
)
public class DepartamentoJpaEntity {

    @Id
    @Column(name = "department_id", nullable = false, updatable = false, length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false, updatable = false)
    private EmpresaJpaEntity empresa;

    @Column(name = "department_name", nullable = false, length = 150)
    private String nome;

    @Column(name = "active", nullable = false)
    private boolean ativo;
    @Column(name = "department_name_normalized", nullable = false, length = 600)
    private String nomeNormalizado;

    protected DepartamentoJpaEntity() {
    }

    public DepartamentoJpaEntity(String id, EmpresaJpaEntity empresa, String nome) {
        this.id = id;
        this.empresa = empresa;
        this.nome = nome;
        this.ativo = true;
        this.nomeNormalizado = NormalizacaoNomeOrganizacional.normalizar(nome);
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

    public boolean isAtivo() {
        return ativo;
    }

    public void atualizarNome(String nome) {
        this.nome = nome;
        this.nomeNormalizado = NormalizacaoNomeOrganizacional.normalizar(nome);
    }
}
