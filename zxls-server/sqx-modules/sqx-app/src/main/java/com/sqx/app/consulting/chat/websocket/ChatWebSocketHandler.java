package com.sqx.app.consulting.chat.websocket;

import com.sqx.app.consulting.chat.service.ChatBizService;
import com.sqx.common.websocket.constants.WebSocketConstants;
import com.sqx.common.websocket.holder.WebSocketSessionHolder;
import com.sqx.common.websocket.utils.WebSocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import javax.annotation.Resource;
import java.io.IOException;

/**
 * 咨询聊天 WebSocket（HeartBeat + JSON 消息）
 */
@Slf4j
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final String HEARTBEAT = "HeartBeat";

    @Resource
    private ChatBizService chatBizService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        String sessionKey = (String) session.getAttributes().get(WebSocketConstants.LOGIN_KEY);
        if (StringUtils.isBlank(sessionKey)) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        WebSocketSessionHolder.addSession(Long.valueOf(sessionKey), session);
        log.info("[chat-ws] 连接成功 sessionId={} userId={}", session.getId(), sessionKey);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        if (HEARTBEAT.equals(payload)) {
            WebSocketUtils.sendMessage(session, HEARTBEAT);
            return;
        }
        String sessionKey = (String) session.getAttributes().get(WebSocketConstants.LOGIN_KEY);
        if (StringUtils.isBlank(sessionKey)) {
            return;
        }
        chatBizService.handleWsMessage(payload, Long.valueOf(sessionKey));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String sessionKey = (String) session.getAttributes().get(WebSocketConstants.LOGIN_KEY);
        if (StringUtils.isNotBlank(sessionKey)) {
            WebSocketSessionHolder.removeSession(Long.valueOf(sessionKey));
        }
        log.info("[chat-ws] 连接关闭 sessionId={} userId={}", session.getId(), sessionKey);
    }
}
