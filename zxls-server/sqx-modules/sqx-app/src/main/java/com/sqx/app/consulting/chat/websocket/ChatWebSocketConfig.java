package com.sqx.app.consulting.chat.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

/**
 * 咨询聊天 WebSocket 路径（§4.11.5 + uniapp chatSocket/{userId}）
 */
@Slf4j
@Configuration
@EnableWebSocket
public class ChatWebSocketConfig {

    public static final String CHAT_SOCKET_PATH = "chatSocket/{userId}";
    public static final String WS_CHAT_PATH = "ws/chat";

    @Bean
    public WebSocketConfigurer chatWebSocketConfigurer(ChatWebSocketHandler chatWebSocketHandler,
                                                       HandshakeInterceptor chatHandshakeInterceptor) {
        return registry -> {
            log.info("[chat-ws] 注册路径: {} , {}", CHAT_SOCKET_PATH, WS_CHAT_PATH);
            registry.addHandler(chatWebSocketHandler, CHAT_SOCKET_PATH, WS_CHAT_PATH)
                    .addInterceptors(chatHandshakeInterceptor)
                    .setAllowedOrigins("*");
        };
    }

    @Bean
    public HandshakeInterceptor chatHandshakeInterceptor() {
        return new ChatWebSocketInterceptor();
    }
}
