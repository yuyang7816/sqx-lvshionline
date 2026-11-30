package com.sqx.app.consulting.chat.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 历史消息项（§4.11.3）
 */
@Data
public class ChatMessageVo {

    @Schema(description = "发送者用户ID（msgInfo userId 兼容）")
    private Long userId;

    @Schema(description = "发送者用户ID")
    private Long senderUserId;

    @Schema(description = "发送者头像")
    private String avatar;

    @Schema(description = "消息类型 messageType")
    private Integer messageType;

    @Schema(description = "消息内容")
    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
