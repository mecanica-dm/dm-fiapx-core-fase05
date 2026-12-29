package com.fiapx.core.auth.domain.model;

import com.fiapx.core.shared.model.AuditableModel;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.ZonedDateTime;
import java.util.UUID;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken extends AuditableModel {

    @Id
    private UUID id;

    private UUID userId;

    private String tokenHash;

    private ZonedDateTime expiresAt;

    private ZonedDateTime revokedAt;

    @Version
    private Long version;

    protected RefreshToken() {
    }

    private RefreshToken(UUID id, UUID userId, String tokenHash, ZonedDateTime expiresAt) {
        this.id = id;
        this.userId = userId;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public static RefreshToken create(UUID userId, String tokenHash, ZonedDateTime expiresAt) {
        return new RefreshToken(UUID.randomUUID(), userId, tokenHash, expiresAt);
    }

    public boolean isActive(ZonedDateTime now) {
        return isNull(revokedAt) && expiresAt.isAfter(now);
    }

    public boolean isRevoked() {
        return nonNull(revokedAt);
    }

    public void revoke(ZonedDateTime now) {
        if (isNull(revokedAt)) {
            revokedAt = now;
        }
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTokenHash() {
        return tokenHash;
    }
}
