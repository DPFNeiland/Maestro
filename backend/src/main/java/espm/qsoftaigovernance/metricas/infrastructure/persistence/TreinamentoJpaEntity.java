package espm.qsoftaigovernance.metricas.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "training_records")
public class TreinamentoJpaEntity {

    @Id
    @Column(name = "training_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "employee_id", nullable = false, updatable = false, length = 64)
    private String colaboradorId;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "course_name", nullable = false, length = 200)
    private String nomeCurso;

    @Column(name = "course_category", nullable = false, length = 100)
    private String categoriaCurso;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDate dataInscricao;

    @Column(name = "completion_date")
    private LocalDate dataConclusao;

    @Column(name = "completion_status", nullable = false, length = 50)
    private String statusConclusao;

    @Column(name = "score", precision = 5, scale = 2)
    private BigDecimal nota;

    @Column(name = "duration_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal duracaoHoras;

    protected TreinamentoJpaEntity() {
    }

    public TreinamentoJpaEntity(
            String id,
            String colaboradorId,
            String empresaId,
            String nomeCurso,
            String categoriaCurso,
            LocalDate dataInscricao,
            LocalDate dataConclusao,
            String statusConclusao,
            BigDecimal nota,
            BigDecimal duracaoHoras
    ) {
        this.id = id;
        this.colaboradorId = colaboradorId;
        this.empresaId = empresaId;
        this.nomeCurso = nomeCurso;
        this.categoriaCurso = categoriaCurso;
        this.dataInscricao = dataInscricao;
        this.dataConclusao = dataConclusao;
        this.statusConclusao = statusConclusao;
        this.nota = nota;
        this.duracaoHoras = duracaoHoras;
    }

    public String getId() {
        return id;
    }

    public String getColaboradorId() {
        return colaboradorId;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public String getNomeCurso() {
        return nomeCurso;
    }

    public String getCategoriaCurso() {
        return categoriaCurso;
    }

    public LocalDate getDataInscricao() {
        return dataInscricao;
    }

    public LocalDate getDataConclusao() {
        return dataConclusao;
    }

    public String getStatusConclusao() {
        return statusConclusao;
    }

    public BigDecimal getNota() {
        return nota;
    }

    public BigDecimal getDuracaoHoras() {
        return duracaoHoras;
    }
}
