package com.sqx.app.consulting.chat.domain.bo;

import com.sqx.common.mybatis.domain.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 管理端会话分页
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ChatAdminSessionPageBo extends PageParam {

    @Schema(description = "关键词（最后消息摘要）")
    private String keyword;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "订单ID")
    private Long orderId;
}
