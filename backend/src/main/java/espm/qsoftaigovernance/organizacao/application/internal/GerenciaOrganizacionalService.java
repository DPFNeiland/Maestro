package espm.qsoftaigovernance.organizacao.application.internal;

import espm.qsoftaigovernance.organizacao.application.DadosOrganizacionaisInvalidosException;
import espm.qsoftaigovernance.organizacao.application.GerenciaOrganizacionalUseCase;
import espm.qsoftaigovernance.organizacao.application.spi.GerenciaOrganizacionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class GerenciaOrganizacionalService implements GerenciaOrganizacionalUseCase {

    private static final int TAMANHO_MAXIMO_PAGINA = 100;
    private final GerenciaOrganizacionalRepository repository;

    public GerenciaOrganizacionalService(GerenciaOrganizacionalRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public Gerente promover(String empresaId, String funcionarioId, boolean principal) {
        return repository.promover(id(empresaId, "empresa"), id(funcionarioId, "funcionário"), principal);
    }

    @Override
    @Transactional
    public Gerente atualizar(String empresaId, String gerenteId, String departamentoId, boolean principal) {
        return repository.atualizar(
                id(empresaId, "empresa"), id(gerenteId, "gerente"),
                id(departamentoId, "departamento"), principal
        );
    }

    @Override
    @Transactional
    public void despromover(String empresaId, String gerenteId) {
        repository.despromover(id(empresaId, "empresa"), id(gerenteId, "gerente"));
    }

    @Override
    @Transactional
    public void removerCondicaoPrincipal(String empresaId, String gerenteId) {
        repository.removerCondicaoPrincipal(
                id(empresaId, "empresa"), id(gerenteId, "gerente")
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Gerente> consultar(String empresaId, String gerenteId) {
        return repository.consultar(id(empresaId, "empresa"), id(gerenteId, "gerente"));
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaGerentes listar(String empresaId, String departamentoId, int pagina, int tamanho) {
        validarPaginacao(pagina, tamanho);
        return repository.listar(
                id(empresaId, "empresa"),
                departamentoId == null ? null : id(departamentoId, "departamento"),
                pagina,
                tamanho
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Colaborador>
    consultarFuncionario(String empresaId, String departamentoId, String funcionarioId) {
        return repository.consultarFuncionario(
                id(empresaId, "empresa"), id(departamentoId, "departamento"),
                id(funcionarioId, "funcionário")
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaColaboradores listarFuncionarios(
            String empresaId, String departamentoId, int pagina, int tamanho
    ) {
        validarPaginacao(pagina, tamanho);
        return repository.listarFuncionarios(
                id(empresaId, "empresa"), id(departamentoId, "departamento"), pagina, tamanho
        );
    }

    private static String id(String valor, String campo) {
        if (valor == null || valor.isBlank() || valor.length() > 64 || valor.indexOf('\0') >= 0) {
            throw new DadosOrganizacionaisInvalidosException(
                    "O identificador de " + campo + " é obrigatório e deve possuir no máximo 64 caracteres"
            );
        }
        return valor;
    }

    private static void validarPaginacao(int pagina, int tamanho) {
        if (pagina < 0 || tamanho < 1 || tamanho > TAMANHO_MAXIMO_PAGINA
                || (long) pagina * tamanho > Integer.MAX_VALUE) {
            throw new DadosOrganizacionaisInvalidosException(
                    "A página deve ser não negativa e o tamanho deve estar entre 1 e 100"
            );
        }
    }
}
