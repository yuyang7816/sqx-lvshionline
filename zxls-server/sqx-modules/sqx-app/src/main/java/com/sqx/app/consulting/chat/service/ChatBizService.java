package com.sqx.app.consulting.chat.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.consulting.chat.domain.bo.ChatSendBo;
import com.sqx.app.consulting.chat.domain.bo.ChatSessionInfoBo;
import com.sqx.app.consulting.chat.domain.bo.ChatSessionPageBo;
import com.sqx.app.consulting.chat.domain.vo.ChatContentListVo;
import com.sqx.app.consulting.chat.domain.vo.ChatMessageVo;
import com.sqx.app.consulting.chat.domain.vo.ChatSessionInfoVo;
import com.sqx.app.consulting.chat.domain.vo.ChatSessionVo;
import com.sqx.app.consulting.chat.domain.vo.ChatUnreadCountVo;

/**
 * 会话 IM 业务（§4.11）
 */
public interface ChatBizService {

    IPage<ChatSessionVo> sessionPage(ChatSessionPageBo bo, Long userId);

    ChatSessionInfoVo sessionInfo(ChatSessionInfoBo bo, Long userId);

    ChatContentListVo selectChatContent(Long chatConversationId, Long indentId, Long page, Long limit, Long userId);

    ChatContentListVo selectChatContent(Long chatConversationId, Long indentId, Long page, Long limit, Long userId, Boolean peerAll);

    java.util.List<ChatSessionVo> peerSessionList(Long conversationId, Long userId);

    ChatMessageVo send(ChatSendBo bo, Long userId);

    Integer getChatStatus(Long chatConversationId, Long userId);

    void delete(Long chatConversationId, Long userId);

    ChatUnreadCountVo unreadCount(Long userId);

    /**
     * WebSocket 入站消息（chatSocket 路径 JSON）
     */
    void handleWsMessage(String payload, Long senderUserId);
}
