package com.chat.chatting.config;

import org.springframework.stereotype.Component;

@Component
public class JwtProperties {

    // 밀리초 단위 (JWT 생성 시 사용)
    public static final long ACCESS_TOKEN_EXPIRATION_MS = 1000L * 60 * 15; // 15분
    public static final long REFRESH_TOKEN_EXPIRATION_MS = 1000L * 60 * 60 * 24 * 7; // 7일

    // 초 단위 (쿠키 maxAge 등에서 사용)
    public static final int ACCESS_TOKEN_EXPIRATION_SEC = 60 * 15;        // 15분
    public static final int REFRESH_TOKEN_EXPIRATION_SEC = 60 * 60 * 24 * 7; // 7일
}
