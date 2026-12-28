package com.fiapx.core.shared.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SecurityConfigTest {

    private final SecurityConfig config = new SecurityConfig();
    private final JwtProperties properties = properties("unit-test-secret-0123456789-0123456789");
    private final JwtDecoder decoder = config.jwtDecoder(properties);

    @Test
    @DisplayName("Deve aceitar um token válido")
    void shouldDecodeWhenTokenIsValid() {
        String token = token(properties, "issuer-test", Instant.now());

        assertThat(decoder.decode(token).getSubject()).isEqualTo("user-id");
    }

    @Test
    @DisplayName("Deve recusar token expirado, de outro emissor ou com outro segredo")
    void shouldRejectWhenTokenIsNotTrusted() {
        String expired = token(properties, "issuer-test", Instant.now().minus(Duration.ofHours(3)));
        String otherIssuer = token(properties, "outro", Instant.now());
        String otherSecret = token(properties("another-secret-0123456789-0123456789"), "issuer-test", Instant.now());

        assertThatThrownBy(() -> decoder.decode(expired)).isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> decoder.decode(otherIssuer)).isInstanceOf(JwtException.class);
        assertThatThrownBy(() -> decoder.decode(otherSecret)).isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("Deve codificar a senha com hash que confere apenas com a original")
    void shouldMatchOnlyOriginalPasswordWhenEncoded() {
        PasswordEncoder encoder = config.passwordEncoder();
        String hash = encoder.encode("senha-forte");

        assertThat(hash).isNotEqualTo("senha-forte");
        assertThat(encoder.matches("senha-forte", hash)).isTrue();
        assertThat(encoder.matches("errada", hash)).isFalse();
    }

    private static JwtProperties properties(String secret) {
        return new JwtProperties(secret, "issuer-test", Duration.ofHours(2));
    }

    private String token(JwtProperties signer, String issuer, Instant issuedAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject("user-id")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(Duration.ofHours(2)))
                .build();
        return config.jwtEncoder(signer)
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
