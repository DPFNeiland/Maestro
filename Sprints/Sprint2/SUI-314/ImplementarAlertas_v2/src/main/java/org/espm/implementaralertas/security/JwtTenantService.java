package org.espm.implementaralertas.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class JwtTenantService {

    public String currentTenantId(Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthenticationToken)) {
            throw new IllegalStateException("Autenticação JWT obrigatória");
        }

        String tenantId = jwtAuthenticationToken.getToken().getClaimAsString("tenant_id");
        if (tenantId == null || tenantId.isBlank()) {
            throw new IllegalStateException("O JWT não contém o claim tenant_id");
        }
        return tenantId;
    }
}
