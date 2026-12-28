package com.fiapx.core.user.app;

import com.fiapx.core.shared.exception.ConflictException;
import com.fiapx.core.user.domain.model.User;
import com.fiapx.core.user.domain.repository.UserDomainRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserDomainRepository repository;
    @Mock
    PasswordEncoder passwordEncoder;
    @InjectMocks
    UserService service;

    @Test
    @DisplayName("Deve gravar o usuário com a senha codificada")
    void shouldSaveWithEncodedPasswordWhenEmailIsFree() {
        when(passwordEncoder.encode("senha-forte")).thenReturn("hash");
        when(repository.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        User user = service.create("Ana", "Ana@Example.com", "senha-forte");

        assertThat(user.getEmail()).isEqualTo("ana@example.com");
        assertThat(user.getPassword()).isEqualTo("hash");
    }

    @Test
    @DisplayName("Deve recusar e-mail já cadastrado sem gravar")
    void shouldThrowConflictWhenEmailExists() {
        when(passwordEncoder.encode("senha-forte")).thenReturn("hash");
        when(repository.existsByEmail("ana@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create("Ana", "ana@example.com", "senha-forte"))
                .isInstanceOf(ConflictException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("Deve tratar cadastro simultâneo recusado pelo banco como conflito")
    void shouldThrowConflictWhenDatabaseRejectsDuplicate() {
        when(passwordEncoder.encode("senha-forte")).thenReturn("hash");
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("unique"));

        assertThatThrownBy(() -> service.create("Ana", "ana@example.com", "senha-forte"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    @DisplayName("Deve buscar pelo e-mail normalizado")
    void shouldSearchNormalizedEmailWhenFindingByEmail() {
        User user = User.create("Ana", "ana@example.com", "hash");
        when(repository.findByEmail("ana@example.com")).thenReturn(Optional.of(user));

        assertThat(service.findByEmail(" ANA@example.com ")).contains(user);
    }

    @Test
    @DisplayName("Deve buscar o usuário pelo id")
    void shouldReturnUserWhenIdExists() {
        User user = User.create("Ana", "ana@example.com", "hash");
        when(repository.findByIdOrThrow(user.getId())).thenReturn(user);

        assertThat(service.getById(user.getId())).isSameAs(user);
    }
}
