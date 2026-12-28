package com.fiapx.core.user.adapter.out.repository;

import com.fiapx.core.shared.exception.NotFoundException;
import com.fiapx.core.support.IntegrationTest;
import com.fiapx.core.user.domain.model.User;
import com.fiapx.core.user.domain.repository.UserDomainRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserRepositoryIT extends IntegrationTest {

    @Autowired
    UserRepository users;
    @Autowired
    UserDomainRepository repository;

    @BeforeEach
    void clean() {
        users.deleteAll();
    }

    @Test
    @DisplayName("Deve gravar com o id do domínio e preencher a auditoria")
    void shouldKeepDomainIdAndFillAuditDatesWhenSaved() {
        User user = User.create("Ana", "ana@example.com", "hash");

        User saved = repository.saveAndFlush(user);

        assertThat(saved.getId()).isEqualTo(user.getId());
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Deve encontrar o usuário pelo e-mail")
    void shouldFindUserWhenEmailExists() {
        repository.saveAndFlush(User.create("Ana", "ana@example.com", "hash"));

        assertThat(repository.existsByEmail("ana@example.com")).isTrue();
        assertThat(repository.findByEmail("ana@example.com")).isPresent();
        assertThat(repository.existsByEmail("outra@example.com")).isFalse();
    }

    @Test
    @DisplayName("Deve recusar e-mail repetido pela constraint do banco")
    void shouldFailWhenEmailIsDuplicated() {
        repository.saveAndFlush(User.create("Ana", "ana@example.com", "hash"));
        User duplicated = User.create("Outra", "ana@example.com", "hash");

        assertThatThrownBy(() -> repository.saveAndFlush(duplicated))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Deve lançar NotFound quando o id não existir")
    void shouldThrowNotFoundWhenIdDoesNotExist() {
        assertThatThrownBy(() -> repository.findByIdOrThrow(UUID.randomUUID()))
                .isInstanceOf(NotFoundException.class);
    }
}
