package com.sqx.app.consulting.indent.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 取消订单（§4.9.8）
 */
@Data
public class IndentCancelBo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "取消原因")
    private String reason;
}
