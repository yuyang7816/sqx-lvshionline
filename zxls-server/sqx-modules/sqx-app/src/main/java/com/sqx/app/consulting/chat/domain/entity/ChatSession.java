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
 * 咨询会话（chat_session）
 */
@Getter
@Setter
@TableName("chat_session")
@Schema(name = "ChatSession", description = "咨询会话")
public class ChatSession implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "会话ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "关联订单ID")
    @TableField("order_id")
    private Long orderId;

    @Schema(description = "用户ID")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "律师ID")
    @TableField("practitioner_id")
    private Long practitionerId;

    @Schema(description = "最后一条消息摘要")
    @TableField("last_msg")
    private String lastMsg;

    @Schema(description = "最后消息时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("last_time")
    private LocalDateTime lastTime;

    @Schema(description = "用户侧软删：1已删")
    @TableField("user_hidden")
    private Integer userHidden;

    @Schema(description = "律师侧软删：1已删")
    @TableField("practitioner_hidden")
    private Integer practitionerHidden;

    @Schema(description = "用户未读数")
    @TableField("user_unread")
    private Integer userUnread;

    @Schema(description = "律师未读数")
    @TableField("practitioner_unread")
    private Integer practitionerUnread;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(value = "update_time", fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
