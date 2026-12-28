package com.fiapx.core.user.domain.model;

import com.fiapx.core.shared.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    @DisplayName("Deve criar o usuário com id e dados normalizados")
    void shouldCreateWithIdAndNormalizedDataWhenDataIsValid() {
        User user = User.create(" Ana ", " Ana@Example.com ", "hash");

        assertThat(user.getId()).isNotNull();
        assertThat(user.getName()).isEqualTo("Ana");
        assertThat(user.getEmail()).isEqualTo("ana@example.com");
        assertThat(user.getPassword()).isEqualTo("hash");
    }

    @Test
    @DisplayName("Deve recusar campos obrigatórios ausentes")
    void shouldThrowWhenRequiredDataIsMissing() {
        assertThatThrownBy(() -> User.create(" ", "ana@example.com", "hash")).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> User.create("Ana", null, "hash")).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> User.create("Ana", "ana@example.com", "")).isInstanceOf(DomainException.class);
    }
}
