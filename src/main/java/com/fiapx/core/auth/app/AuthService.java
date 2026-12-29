package com.fiapx.core.auth.app;

import com.fiapx.core.auth.adapter.in.api.dto.LoginRequest;
import com.fiapx.core.auth.adapter.in.api.dto.RegisterRequest;
import com.fiapx.core.auth.adapter.in.api.dto.Session;
import com.fiapx.core.shared.exception.InvalidCredentialsException;
import com.fiapx.core.user.domain.model.User;
import com.fiapx.core.user.app.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserService userService, PasswordEncoder passwordEncoder, TokenService tokenService,
                       RefreshTokenService refreshTokenService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.refreshTokenService = refreshTokenService;
    }

    public User register(RegisterRequest request) {
        return userService.create(request.name(), request.email(), request.password());
    }

    public Session login(LoginRequest request) {
        User user = userService.findByEmail(request.email())
                .filter(found -> passwordEncoder.matches(request.password(), found.getPassword()))
                .orElseThrow(InvalidCredentialsException::new);
        return new Session(tokenService.issue(user), refreshTokenService.issue(user.getId()));
    }

    public Session refresh(String refreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokenService.rotate(refreshToken);
        User user = userService.getById(rotation.userId());
        return new Session(tokenService.issue(user), rotation.refreshToken());
    }

    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }
}
