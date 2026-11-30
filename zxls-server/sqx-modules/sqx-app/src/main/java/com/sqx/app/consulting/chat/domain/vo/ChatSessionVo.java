package com.sqx.app.consulting.chat.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会话列表项（§4.11.1）
 */
@Data
public class ChatSessionVo {

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "对方姓名")
    private String peerName;

    @Schema(description = "对方头像")
    private String peerAvatar;

    @Schema(description = "咨询类型文案")
    private String consultTypeText;

    @Schema(description = "法律分类名称")
    private String troubleName;

    @Schema(description = "最后消息摘要")
    private String lastContent;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最后消息时间")
    private LocalDateTime lastTime;

    @Schema(description = "未读数")
    private Integer unreadCount;

    @Schema(description = "订单状态 orderStatus")
    private Integer orderStatus;
}
