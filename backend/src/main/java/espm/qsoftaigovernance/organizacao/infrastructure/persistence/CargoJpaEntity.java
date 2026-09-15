package espm.qsoftaigovernance.organizacao.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.Locale;

@Entity
@Table(
        name = "job_roles",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_job_roles_tenant_id", columnNames = {"company_id", "job_role_id"}),
                @UniqueConstraint(name = "uk_job_roles_company_name", columnNames = {"company_id", "job_role_name"}),
                @UniqueConstraint(
                        name = "uk_job_roles_company_name_normalized",
                        columnNames = {"company_id", "job_role_name_normalized"}
                )
        }
)
public class CargoJpaEntity {

    @Id
    @Column(name = "job_role_id", nullable = false, updatable = false, length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false, updatable = false)
    private EmpresaJpaEntity empresa;

    @Column(name = "job_role_name", nullable = false, length = 150)
    private String nome;

    @Column(name = "job_role_name_normalized", nullable = false, length = 600)
    private String nomeNormalizado;

    protected CargoJpaEntity() {
    }

    public CargoJpaEntity(String id, EmpresaJpaEntity empresa, String nome) {
        this.id = id;
        this.empresa = empresa;
        this.nome = nome;
        this.nomeNormalizado = normalizarNome(nome);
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

    public void atualizarNome(String nome) {
        this.nome = nome;
        this.nomeNormalizado = normalizarNome(nome);
    }

    private static String normalizarNome(String nome) {
        return nome.strip().toLowerCase(Locale.ROOT);
    }
}
