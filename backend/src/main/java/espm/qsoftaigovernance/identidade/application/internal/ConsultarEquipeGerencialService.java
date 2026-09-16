package espm.qsoftaigovernance.identidade.application.internal;

import espm.qsoftaigovernance.identidade.application.ConsultarEquipeGerencialUseCase;
import espm.qsoftaigovernance.identidade.application.EscopoEmpresaUseCase;
import espm.qsoftaigovernance.identidade.application.UsuarioNaoEncontradoException;
import espm.qsoftaigovernance.identidade.application.spi.UsuarioAdministracaoRepository;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Colaborador;
import espm.qsoftaigovernance.organizacao.application.GerenciaOrganizacionalUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ConsultarEquipeGerencialService implements ConsultarEquipeGerencialUseCase {

    private final EscopoEmpresaUseCase escopo;
    private final GerenciaOrganizacionalUseCase organizacao;
    private final UsuarioAdministracaoRepository usuarios;

    public ConsultarEquipeGerencialService(
            EscopoEmpresaUseCase escopo,
            GerenciaOrganizacionalUseCase organizacao,
            UsuarioAdministracaoRepository usuarios
    ) {
        this.escopo = escopo;
        this.organizacao = organizacao;
        this.usuarios = usuarios;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaFuncionarios listar(String empresaId, String departamentoId, int pagina, int tamanho) {
        escopo.exigirGerencia(empresaId, departamentoId);
        var resultado = organizacao.listarFuncionarios(empresaId, departamentoId, pagina, tamanho);
        var usuariosPorId = usuarios.consultarTodos(
                empresaId, resultado.itens().stream().map(Colaborador::id).toList()
        ).stream().collect(Collectors.toMap(UsuarioAdministracaoRepository.Usuario::id, Function.identity()));
        var itens = resultado.itens().stream().map(item -> detalhar(
                item, Optional.ofNullable(usuariosPorId.get(item.id()))
                        .orElseThrow(UsuarioNaoEncontradoException::new)
        )).toList();
        return new PaginaFuncionarios(
                itens, resultado.pagina(), resultado.tamanho(),
                resultado.totalElementos(), resultado.totalPaginas()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FuncionarioDetalhe> consultar(
            String empresaId, String departamentoId, String funcionarioId
    ) {
        escopo.exigirGerenciaSobreFuncionario(empresaId, departamentoId, funcionarioId);
        return organizacao.consultarFuncionario(empresaId, departamentoId, funcionarioId)
                .map(item -> detalhar(item, usuarios.consultar(empresaId, item.id())
                        .orElseThrow(UsuarioNaoEncontradoException::new)));
    }

    private static FuncionarioDetalhe detalhar(
            Colaborador funcionario, UsuarioAdministracaoRepository.Usuario usuario
    ) {
        return new FuncionarioDetalhe(
                funcionario.id(), usuario.email(), funcionario.empresa(), funcionario.departamento(),
                funcionario.cargo(), funcionario.senioridade(), funcionario.dataContratacao(),
                funcionario.centroCusto(), usuario.ativo(), usuario.perfil()
        );
    }
}
