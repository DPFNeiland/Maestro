package espm.qsoftaigovernance.identidade.application;

import java.time.Instant;
import java.time.LocalDate;

public interface GerenciarMeuPerfilUseCase {

    Perfil consultar(String usuarioId);

    Perfil atualizarApresentacao(String usuarioId, AtualizarApresentacao comando);

    void alterarSenha(String usuarioId, AlterarSenha comando);

    record AtualizarApresentacao(String nomePreferencia, String avatarDataUrl) {
    }

    record AlterarSenha(String senhaAtual, String novaSenha) {
    }

    record Perfil(
            String id,
            String nomeCompleto,
            String nomePreferencia,
            String avatarDataUrl,
            String email,
            String empresaId,
            String empresaNome,
            String departamentoId,
            String departamentoNome,
            String cargo,
            String senioridade,
            LocalDate dataContratacao,
            String centroCusto,
            String gerenteNome,
            PapelAcesso perfil,
            boolean ativo,
            Instant ultimoAcesso
    ) {
        public String nomeExibicao() {
            return nomePreferencia == null || nomePreferencia.isBlank() ? nomeCompleto : nomePreferencia;
        }
    }
}
