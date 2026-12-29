package com.fiapx.core.auth.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class AuthExceptions {

    private AuthExceptions() {
    }

    public static class InvalidRefreshToken extends ResponseStatusException {
        public InvalidRefreshToken() {
            super(HttpStatus.UNAUTHORIZED, "Sessão inválida ou expirada");
        }
    }
}
