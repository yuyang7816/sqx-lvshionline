package com.sqx.app.consulting.chat.websocket;

import com.sqx.common.core.utils.SpringContextHolder;
import com.sqx.common.shiro.utils.JwtUtil;
import com.sqx.common.websocket.constants.WebSocketConstants;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import javax.servlet.http.HttpServletRequest;
import java.net.URI;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 咨询聊天 WebSocket 握手鉴权（chatSocket/{userId} 与 ws/chat）
 */
@Slf4j
public class ChatWebSocketInterceptor implements HandshakeInterceptor {

    private static final Pattern CHAT_SOCKET_PATH = Pattern.compile(".*/chatSocket/(\\d+).*");

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        HttpServletRequest servletRequest = ((ServletServerHttpRequest) request).getServletRequest();
        JwtUtil jwtUtil = SpringContextHolder.getBean(JwtUtil.class);
        String token = servletRequest.getHeader(jwtUtil.getHeader());
        if (StringUtils.isBlank(token)) {
            token = servletRequest.getParameter("token");
        }
        if (StringUtils.isBlank(token)) {
            log.error("[chat-ws] token 为空，拒绝连接");
            return false;
        }
        Claims claims = jwtUtil.getClaimByToken(token);
        if (claims == null || jwtUtil.isTokenExpired(claims.getExpiration())) {
            log.error("[chat-ws] token 失效，拒绝连接");
            return false;
        }
        Long tokenUserId = jwtUtil.getUserId(claims);
        if (tokenUserId == null) {
            log.error("[chat-ws] token 无法解析用户，拒绝连接");
            return false;
        }
        Long pathUserId = extractPathUserId(request.getURI());
        if (pathUserId != null && !pathUserId.equals(tokenUserId)) {
            log.error("[chat-ws] token 用户与路径 userId 不一致 token={} path={}", tokenUserId, pathUserId);
            return false;
        }
        attributes.put(WebSocketConstants.LOGIN_KEY, String.valueOf(tokenUserId));
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // no-op
    }

    private Long extractPathUserId(URI uri) {
        if (uri == null) {
            return null;
        }
        Matcher matcher = CHAT_SOCKET_PATH.matcher(uri.getPath());
        if (matcher.matches()) {
            return Long.valueOf(matcher.group(1));
        }
        return null;
    }
}
