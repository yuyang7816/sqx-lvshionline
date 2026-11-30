package com.sqx.app.consulting.chat.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 会话消息（chat_message）
 */
@Getter
@Setter
@TableName("chat_message")
@Schema(name = "ChatMessage", description = "会话消息")
public class ChatMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "消息ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "会话ID")
    @TableField("session_id")
    private Long sessionId;

    @Schema(description = "发送者用户ID")
    @TableField("sender_user_id")
    private Long senderUserId;

    @Schema(description = "消息类型 messageType")
    @TableField("message_type")
    private Integer messageType;

    @Schema(description = "消息内容")
    @TableField("content")
    private String content;

    @Schema(description = "扩展 JSON（处方卡片等）")
    @TableField("extra_json")
    private String extraJson;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
