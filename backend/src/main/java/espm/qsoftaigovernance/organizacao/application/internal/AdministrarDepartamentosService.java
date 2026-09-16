package espm.qsoftaigovernance.organizacao.application.internal;

import espm.qsoftaigovernance.organizacao.application.AdministrarDepartamentosUseCase;
import espm.qsoftaigovernance.organizacao.application.DadosOrganizacionaisInvalidosException;
import espm.qsoftaigovernance.organizacao.application.RecursoOrganizacionalNaoEncontradoException;
import espm.qsoftaigovernance.organizacao.application.spi.DepartamentoAdminRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdministrarDepartamentosService implements AdministrarDepartamentosUseCase {

    private final DepartamentoAdminRepository repository;

    public AdministrarDepartamentosService(DepartamentoAdminRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina listar(Filtro filtro) {
        return repository.listar(filtro);
    }

    @Override
    @Transactional(readOnly = true)
    public Catalogos catalogos() {
        return repository.catalogos();
    }

    @Override
    @Transactional
    public DepartamentoResumo cadastrar(SalvarDepartamento comando) {
        validar(comando, true);
        return repository.criar(
                texto(comando.id(), "identificador", 64), texto(comando.empresaId(), "empresa", 64),
                texto(comando.nome(), "nome", 150), opcional(comando.gerenteId()), comando.ativo()
        );
    }

    @Override
    @Transactional
    public DepartamentoResumo atualizar(String empresaId, String departamentoId, SalvarDepartamento comando) {
        validar(comando, false);
        var empresa = texto(empresaId, "empresa", 64);
        var departamento = texto(departamentoId, "departamento", 64);
        var gerente = opcional(comando.gerenteId());
        validarGerente(empresa, departamento, gerente);
        return repository.atualizar(
                empresa, departamento, texto(comando.nome(), "nome", 150), gerente, comando.ativo()
        );
    }

    @Override
    @Transactional
    public void alterarStatus(String empresaId, String departamentoId, boolean ativo) {
        repository.alterarStatus(
                texto(empresaId, "empresa", 64), texto(departamentoId, "departamento", 64), ativo
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Detalhe consultar(String empresaId, String departamentoId) {
        return repository.consultar(
                texto(empresaId, "empresa", 64), texto(departamentoId, "departamento", 64)
        );
    }

    private void validar(SalvarDepartamento comando, boolean criacao) {
        if (comando == null) throw invalido("Os dados do departamento são obrigatórios");
        var empresa = texto(comando.empresaId(), "empresa", 64);
        texto(comando.nome(), "nome", 150);
        if (criacao) {
            texto(comando.id(), "identificador", 64);
            if (!repository.empresaExiste(empresa)) {
                throw new RecursoOrganizacionalNaoEncontradoException("Empresa");
            }
            if (opcional(comando.gerenteId()) != null) {
                throw invalido("Defina o gerente depois que ele estiver vinculado ao novo departamento");
            }
        }
    }

    private void validarGerente(String empresaId, String departamentoId, String gerenteId) {
        if (gerenteId != null && !repository.gerenteElegivel(empresaId, departamentoId, gerenteId)) {
            throw invalido("O gerente principal deve estar ativo, possuir perfil de gerente e pertencer ao departamento");
        }
    }

    private static String texto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank()) throw invalido("O campo " + campo + " é obrigatório");
        var normalizado = valor.strip();
        if (normalizado.length() > maximo) throw invalido("O campo " + campo + " excede " + maximo + " caracteres");
        return normalizado;
    }

    private static String opcional(String valor) {
        return valor == null || valor.isBlank() ? null : texto(valor, "gerente", 64);
    }

    private static DadosOrganizacionaisInvalidosException invalido(String mensagem) {
        return new DadosOrganizacionaisInvalidosException(mensagem);
    }
}
