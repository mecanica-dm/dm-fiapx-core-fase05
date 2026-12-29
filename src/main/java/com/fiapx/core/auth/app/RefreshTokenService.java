package com.fiapx.core.auth.app;

import com.fiapx.core.auth.domain.model.RefreshToken;
import com.fiapx.core.auth.domain.repository.RefreshTokenDomainRepository;
import com.fiapx.core.auth.exception.AuthExceptions;
import com.fiapx.core.auth.properties.AuthProperties;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class RefreshTokenService {

    public record Rotation(UUID userId, String refreshToken) {
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    private final RefreshTokenDomainRepository repository;
    private final AuthProperties properties;

    public RefreshTokenService(RefreshTokenDomainRepository repository, AuthProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    public String issue(UUID userId) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(RefreshToken.create(userId, hash(token),
                ZonedDateTime.now().plus(properties.refreshExpiration())));
        return token;
    }

    /** Cada refresh token vale uma vez. Reapresentar um já usado encerra todas as sessões. */
    public Rotation rotate(String token) {
        ZonedDateTime now = ZonedDateTime.now();
        RefreshToken current = repository.findByTokenHash(hash(token))
                .orElseThrow(AuthExceptions.InvalidRefreshToken::new);
        if (current.isRevoked()) {
            repository.findAllByUserIdAndRevokedAtIsNull(current.getUserId()).forEach(other -> {
                other.revoke(now);
                repository.save(other);
            });
        }
        if (!current.isActive(now)) {
            throw new AuthExceptions.InvalidRefreshToken();
        }
        current.revoke(now);
        repository.save(current);
        return new Rotation(current.getUserId(), issue(current.getUserId()));
    }

    public void revoke(String token) {
        repository.findByTokenHash(hash(token)).ifPresent(found -> {
            found.revoke(ZonedDateTime.now());
            repository.save(found);
        });
    }

    // Só o hash é guardado: um vazamento do banco não entrega sessões.
    static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
