package com.sqx.app.consulting.chat.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 会话详情头（§4.11.2）
 */
@Data
public class ChatSessionInfoBo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "会话ID")
    private Long sessionId;
}
