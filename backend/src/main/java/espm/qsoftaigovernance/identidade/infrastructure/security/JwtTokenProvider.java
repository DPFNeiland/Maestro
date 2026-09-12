package espm.qsoftaigovernance.identidade.infrastructure.security;

import espm.qsoftaigovernance.identidade.application.spi.TokenProvider;
import espm.qsoftaigovernance.identidade.application.PapelAcesso;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Emite JWT HS256 e refresh tokens opacos com 256 bits de entropia. */
@Component
public class JwtTokenProvider implements TokenProvider {

    private static final int REFRESH_TOKEN_BYTES = 32;

    private final JwtEncoder jwtEncoder;
    private final JwtProperties properties;
    private final SecureRandom secureRandom = new SecureRandom();

    public JwtTokenProvider(JwtEncoder jwtEncoder, JwtProperties properties) {
        this.jwtEncoder = Objects.requireNonNull(jwtEncoder);
        this.properties = Objects.requireNonNull(properties);
    }

    @Override
    public AccessToken emitirAccessToken(
            String usuarioId,
            String empresaId,
            PapelAcesso papel,
            Instant emitidoEm
    ) {
        var expiraEm = emitidoEm.plus(properties.accessTokenTtl());
        var claimsBuilder = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(usuarioId)
                .id(UUID.randomUUID().toString())
                .issuedAt(emitidoEm)
                .expiresAt(expiraEm)
                .claim("token_use", "access")
                .claim("roles", List.of(papel.name()));
        if (empresaId != null) {
            claimsBuilder.claim("company_id", empresaId);
        }
        var claims = claimsBuilder.build();
        var header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        var valor = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new AccessToken(valor, expiraEm);
    }

    @Override
    public RefreshToken gerarRefreshToken(Instant emitidoEm) {
        var bytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        var valor = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return new RefreshToken(
                valor,
                calcularHashRefreshToken(valor),
                emitidoEm.plus(properties.refreshTokenTtl())
        );
    }

    @Override
    public String calcularHashRefreshToken(String refreshToken) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(refreshToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 não está disponível na JVM", exception);
        }
    }
}
