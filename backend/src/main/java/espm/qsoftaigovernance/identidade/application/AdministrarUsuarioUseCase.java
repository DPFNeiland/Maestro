package espm.qsoftaigovernance.identidade.application;

import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Cargo;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Departamento;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Empresa;

import java.time.LocalDate;
import java.util.Optional;

public interface AdministrarUsuarioUseCase {

    UsuarioDetalhe cadastrar(CadastrarUsuario comando);

    UsuarioDetalhe atualizar(String empresaId, String usuarioId, AtualizarUsuario comando);

    void alterarStatus(String empresaId, String usuarioId, boolean ativo);

    void redefinirSenha(String empresaId, String usuarioId, String senha);

    Optional<UsuarioDetalhe> consultar(String empresaId, String usuarioId);

    record CadastrarUsuario(
            String id,
            String empresaId,
            String departamentoId,
            String cargoId,
            String senioridade,
            LocalDate dataContratacao,
            String centroCusto,
            String nomeCompleto,
            String email,
            String senha,
            PapelAcesso perfil,
            boolean ativo
    ) {
    }

    record AtualizarUsuario(
            String departamentoId,
            String cargoId,
            String senioridade,
            LocalDate dataContratacao,
            String centroCusto,
            String nomeCompleto,
            String email,
            String senha,
            PapelAcesso perfil,
            boolean ativo
    ) {
    }

    record UsuarioDetalhe(
            String id,
            String nomeCompleto,
            String email,
            Empresa empresa,
            Departamento departamento,
            Cargo cargo,
            String senioridade,
            LocalDate dataContratacao,
            String centroCusto,
            PapelAcesso perfil,
            boolean ativo
    ) {
    }
}
