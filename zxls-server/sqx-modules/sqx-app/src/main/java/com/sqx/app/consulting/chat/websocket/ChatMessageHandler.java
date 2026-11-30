package com.sqx.app.consulting.chat.websocket;

import com.sqx.app.consulting.chat.service.ChatBizService;
import com.sqx.common.websocket.domain.MessageDto;
import com.sqx.common.websocket.handler.ICustomMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 通用 WebSocket 消息落库（/ws 路径 MessageEvent 回调）
 */
@Slf4j
@Component
public class ChatMessageHandler implements ICustomMessageHandler {

    @Resource
    private ChatBizService chatBizService;

    @Override
    public void sendMessage(MessageDto messageDto) {
        if (messageDto == null || messageDto.getContent() == null) {
            return;
        }
        log.debug("[chat-ws] 收到通用 WS 消息 targetId={}", messageDto.getTargetId());
        chatBizService.handleWsMessage(messageDto.getContent(), null);
    }
}
