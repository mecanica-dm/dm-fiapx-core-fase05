package com.fiapx.core.auth.app;

import com.fiapx.core.auth.adapter.in.api.dto.LoginRequest;
import com.fiapx.core.auth.adapter.in.api.dto.RegisterRequest;
import com.fiapx.core.auth.adapter.in.api.dto.TokenResponse;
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

    public AuthService(UserService userService, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public User register(RegisterRequest request) {
        return userService.create(request.name(), request.email(), request.password());
    }

    public TokenResponse login(LoginRequest request) {
        User user = userService.findByEmail(request.email())
                .filter(found -> passwordEncoder.matches(request.password(), found.getPassword()))
                .orElseThrow(InvalidCredentialsException::new);
        return tokenService.issue(user);
    }
}
