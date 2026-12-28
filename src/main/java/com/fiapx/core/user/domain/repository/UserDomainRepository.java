package com.fiapx.core.user.domain.repository;

import com.fiapx.core.shared.exception.NotFoundException;
import com.fiapx.core.user.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserDomainRepository {

    boolean existsByEmail(String email);

    User saveAndFlush(User user);

    Optional<User> findByEmail(String email);

    Optional<User> findById(UUID id);

    default User findByIdOrThrow(UUID id) {
        return findById(id).orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
    }
}
