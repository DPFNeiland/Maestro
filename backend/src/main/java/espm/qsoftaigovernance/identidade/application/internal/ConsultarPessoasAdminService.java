package espm.qsoftaigovernance.identidade.application.internal;

import espm.qsoftaigovernance.identidade.application.ConsultarPessoasAdminUseCase;
import espm.qsoftaigovernance.identidade.application.spi.PessoaAdminConsultaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class ConsultarPessoasAdminService implements ConsultarPessoasAdminUseCase {

    private final PessoaAdminConsultaRepository repository;

    public ConsultarPessoasAdminService(PessoaAdminConsultaRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina listar(Filtro filtro) {
        return repository.listar(Objects.requireNonNull(filtro));
    }

    @Override
    @Transactional(readOnly = true)
    public Catalogos catalogos() {
        return repository.catalogos();
    }
}

