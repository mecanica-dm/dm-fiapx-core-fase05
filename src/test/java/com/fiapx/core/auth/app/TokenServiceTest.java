package com.fiapx.core.auth.app;

import com.fiapx.core.auth.adapter.in.api.dto.TokenResponse;
import com.fiapx.core.shared.security.JwtProperties;
import com.fiapx.core.user.domain.model.User;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class
TokenServiceTest {

    private static final String SECRET = "unit-test-secret-0123456789-0123456789";

    private final SecretKey key = new SecretKeySpec(SECRET.getBytes(), "HmacSHA256");
    private final TokenService service = new TokenService(
            new NimbusJwtEncoder(new ImmutableSecret<>(key)),
            new JwtProperties(SECRET, "issuer-test", Duration.ofHours(2)));

    @Test
    @DisplayName("Deve emitir um token Bearer assinado com os dados do usuário")
    void shouldIssueSignedTokenWhenUserIsValid() {
        User user = User.create("Ana", "ana@example.com", "hash");

        TokenResponse response = service.issue(user);
        Jwt jwt = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build()
                .decode(response.token());

        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.expiresIn()).isEqualTo(7200);
        assertThat(jwt.getSubject()).isEqualTo(user.getId().toString());
        assertThat(jwt.getClaimAsString("email")).isEqualTo("ana@example.com");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("issuer-test");
        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofHours(2));
        assertThat(jwt.getClaims()).doesNotContainKey("password");
    }
}
