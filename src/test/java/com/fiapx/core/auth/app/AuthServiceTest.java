package com.fiapx.core.auth.app;

import com.fiapx.core.auth.adapter.in.api.dto.LoginRequest;
import com.fiapx.core.auth.adapter.in.api.dto.RegisterRequest;
import com.fiapx.core.auth.adapter.in.api.dto.Session;
import com.fiapx.core.auth.adapter.in.api.dto.TokenResponse;
import com.fiapx.core.shared.exception.InvalidCredentialsException;
import com.fiapx.core.user.app.UserService;
import com.fiapx.core.user.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserService userService;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    TokenService tokenService;
    @Mock
    RefreshTokenService refreshTokenService;
    @InjectMocks
    AuthService service;

    private final User user = User.create("Ana", "ana@example.com", "hash");

    @Test
    @DisplayName("Deve delegar o cadastro ao serviço de usuário")
    void shouldCreateUserWhenRegistering() {
        when(userService.create("Ana", "ana@example.com", "senha-forte")).thenReturn(user);

        assertThat(service.register(new RegisterRequest("Ana", "ana@example.com", "senha-forte"))).isSameAs(user);
    }

    @Test
    @DisplayName("Deve emitir o token quando a senha confere")
    void shouldIssueTokenWhenCredentialsAreValid() {
        TokenResponse token = new TokenResponse("jwt", "Bearer", 7200);
        when(userService.findByEmail("ana@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senha-forte", "hash")).thenReturn(true);
        when(tokenService.issue(user)).thenReturn(token);

        when(refreshTokenService.issue(user.getId())).thenReturn("refresh");

        assertThat(service.login(new LoginRequest("ana@example.com", "senha-forte")))
                .isEqualTo(new Session(token, "refresh"));
    }

    @Test
    @DisplayName("Deve renovar a sessão a partir do refresh token")
    void shouldIssueNewSessionWhenRefreshing() {
        TokenResponse token = new TokenResponse("jwt", "Bearer", 900);
        when(refreshTokenService.rotate("antigo"))
                .thenReturn(new RefreshTokenService.Rotation(user.getId(), "novo"));
        when(userService.getById(user.getId())).thenReturn(user);
        when(tokenService.issue(user)).thenReturn(token);

        assertThat(service.refresh("antigo")).isEqualTo(new Session(token, "novo"));
    }

    @Test
    @DisplayName("Deve revogar o refresh token no logout")
    void shouldRevokeTokenWhenLoggingOut() {
        service.logout("atual");

        verify(refreshTokenService).revoke("atual");
    }

    @Test
    @DisplayName("Deve recusar senha errada sem emitir token")
    void shouldThrowWhenPasswordDoesNotMatch() {
        when(userService.findByEmail("ana@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.login(new LoginRequest("ana@example.com", "errada")))
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(tokenService);
    }

    @Test
    @DisplayName("Deve recusar usuário inexistente sem emitir token")
    void shouldThrowWhenUserDoesNotExist() {
        when(userService.findByEmail("ninguem@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("ninguem@example.com", "senha-forte")))
                .isInstanceOf(InvalidCredentialsException.class);
        verifyNoInteractions(tokenService);
    }
}
