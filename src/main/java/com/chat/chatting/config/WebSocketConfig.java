package com.chat.chatting.config;

import com.chat.chatting.security.JwtHandshakeIntercepter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration// 스프링 설정 클래스임을 명시
@EnableWebSocket// 웹소켓 기능 활성화
@RequiredArgsConstructor// final 필드를 자동으로 생성자 주입
public class WebSocketConfig implements WebSocketConfigurer {
    // 실제 메시지 주고받는 로직을 처리할 Handler (직접 구현 필요)
    private final WebSocketHandler webSocketHandler;
    private final JwtHandshakeIntercepter jwtHandshakeIntercepter;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry){
        registry
                // /ws/conn 경로로 WebSocket 연결을 허용
                 .addHandler(webSocketHandler, "/ws/conn")
                .addInterceptors(jwtHandshakeIntercepter)

                // CORS 허용 (보통 개발 중에 *로 씀, 운영에서는 제한해야 함)
         .setAllowedOrigins("https://localhost:3000");
    }
}
