package espm.qsoftaigovernance.organizacao.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "companies")
public class EmpresaJpaEntity {

    @Id
    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "company_name", nullable = false, length = 200)
    private String nome;

    @Column(name = "industry", nullable = false, length = 150)
    private String setor;

    @Column(name = "company_size", nullable = false, length = 50)
    private String porte;

    @Column(name = "employee_count", nullable = false)
    private Integer quantidadeColaboradores;

    protected EmpresaJpaEntity() {
    }

    public EmpresaJpaEntity(String id, String nome, String setor, String porte, Integer quantidadeColaboradores) {
        this.id = id;
        this.nome = nome;
        this.setor = setor;
        this.porte = porte;
        this.quantidadeColaboradores = quantidadeColaboradores;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSetor() {
        return setor;
    }

    public String getPorte() {
        return porte;
    }

    public Integer getQuantidadeColaboradores() {
        return quantidadeColaboradores;
    }

    public void atualizar(String nome, String setor, String porte, Integer quantidadeColaboradores) {
        this.nome = nome;
        this.setor = setor;
        this.porte = porte;
        this.quantidadeColaboradores = quantidadeColaboradores;
    }
}
