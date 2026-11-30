package com.sqx.app.consulting.chat.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理端消息 VO（明文）
 */
@Data
public class ChatAdminMessageVo {

    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "会话ID")
    private Long sessionId;

    @Schema(description = "发送者用户ID")
    private Long senderUserId;

    @Schema(description = "发送方角色：1用户 2律师 0系统/未知")
    private Integer senderRole;

    @Schema(description = "发送方角色文案")
    private String senderRoleText;

    @Schema(description = "发送方名称")
    private String senderName;

    @Schema(description = "消息类型 messageType")
    private Integer messageType;

    @Schema(description = "消息内容")
    private String content;

    @Schema(description = "扩展 JSON")
    private String extraJson;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
