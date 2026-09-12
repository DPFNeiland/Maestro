package espm.qsoftaigovernance.identidade.infrastructure.security;

import espm.qsoftaigovernance.identidade.application.AcessoEmpresaNegadoException;
import espm.qsoftaigovernance.identidade.application.EscopoEmpresaUseCase;
import espm.qsoftaigovernance.identidade.application.PapelAcesso;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

/** Obtém o escopo do JWT no backend e impede que o cliente escolha outra empresa. */
@Service
public class EscopoEmpresaJwtService implements EscopoEmpresaUseCase {

    @Override
    public void exigirAcesso(String empresaId) {
        // O contrato de entrada continua responsável por responder 400 a identificadores malformados.
        if (!possuiFormatoDeIdentificador(empresaId)) {
            return;
        }

        var autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (!(autenticacao instanceof JwtAuthenticationToken jwtAuthentication)) {
            throw new AcessoEmpresaNegadoException();
        }

        var jwt = jwtAuthentication.getToken();
        var papeis = jwt.getClaimAsStringList("roles");
        var empresaAutenticada = jwt.getClaimAsString("company_id");
        if (papeis == null
                || !papeis.contains(PapelAcesso.TENANT_USER.name())
                || empresaAutenticada == null
                || !empresaAutenticada.equals(empresaId)) {
            throw new AcessoEmpresaNegadoException();
        }
    }

    private static boolean possuiFormatoDeIdentificador(String valor) {
        if (valor == null || valor.isBlank() || valor.length() > 64) {
            return false;
        }
        for (var indice = 0; indice < valor.length(); indice++) {
            var atual = valor.charAt(indice);
            if (atual == '\0' || Character.isLowSurrogate(atual)) {
                return false;
            }
            if (Character.isHighSurrogate(atual)) {
                if (indice + 1 >= valor.length() || !Character.isLowSurrogate(valor.charAt(indice + 1))) {
                    return false;
                }
                indice++;
            }
        }
        return true;
    }
}
