package com.sqx.app.consulting.chat.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 发送消息（§4.11.4）
 */
@Data
public class ChatSendBo {

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "订单ID（msgInfo indentId 兼容）")
    private Long indentId;

    @Schema(description = "会话/订单ID（前端 chatConversationId 兼容）")
    private Long chatConversationId;

    @Schema(description = "消息类型：1文本 2图片 3语音 4系统 5处方")
    private Integer messageType;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "发送者用户ID（WebSocket JSON 兼容，鉴权以 token 为准）")
    private Long userId;
}
