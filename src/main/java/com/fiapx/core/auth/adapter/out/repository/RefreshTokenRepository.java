package com.fiapx.core.auth.adapter.out.repository;

import com.fiapx.core.auth.domain.model.RefreshToken;
import com.fiapx.core.auth.domain.repository.RefreshTokenDomainRepository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID>, RefreshTokenDomainRepository {
}
