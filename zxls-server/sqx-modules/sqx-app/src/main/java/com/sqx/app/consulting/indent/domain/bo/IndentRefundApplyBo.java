package com.sqx.app.consulting.indent.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 申请退款（§4.9.9）
 */
@Data
public class IndentRefundApplyBo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "退款原因")
    private String reason;
}
