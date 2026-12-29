package com.fiapx.core.auth.adapter.in.api.dto;

public record Session(TokenResponse accessToken, String refreshToken) {
}
