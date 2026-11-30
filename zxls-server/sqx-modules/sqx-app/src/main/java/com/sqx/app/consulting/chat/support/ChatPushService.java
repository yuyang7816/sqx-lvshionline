package com.sqx.app.consulting.chat.support;

import com.alibaba.fastjson2.JSONObject;
import com.sqx.common.websocket.holder.WebSocketSessionHolder;
import com.sqx.common.websocket.utils.WebSocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * WebSocket 推送（§4.11.5：NEW_MESSAGE / ORDER_STATUS_CHANGED / SESSION_CLOSED）
 */
@Slf4j
@Component
public class ChatPushService {

    public static final String EVENT_NEW_MESSAGE = "NEW_MESSAGE";
    public static final String EVENT_ORDER_STATUS_CHANGED = "ORDER_STATUS_CHANGED";
    public static final String EVENT_SESSION_CLOSED = "SESSION_CLOSED";

    public void pushNewMessage(Long targetUserId, Object payload) {
        pushEvent(targetUserId, EVENT_NEW_MESSAGE, payload);
    }

    public void pushOrderStatusChanged(Long targetUserId, Object payload) {
        pushEvent(targetUserId, EVENT_ORDER_STATUS_CHANGED, payload);
    }

    public void pushSessionClosed(Long targetUserId, Object payload) {
        pushEvent(targetUserId, EVENT_SESSION_CLOSED, payload);
    }

    private void pushEvent(Long targetUserId, String event, Object payload) {
        if (targetUserId == null) {
            return;
        }
        JSONObject envelope = new JSONObject();
        envelope.put("event", event);
        envelope.put("data", payload);
        String body = envelope.toJSONString();
        if (!Boolean.TRUE.equals(WebSocketSessionHolder.isOnline(targetUserId))) {
            log.info("[chat-push] 用户离线，跳过推送 userId={} event={}", targetUserId, event);
            return;
        }
        WebSocketUtils.sendMessage(targetUserId, body);
    }
}
