package com.sqx.app.consulting.indent.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 订单操作入参（开始/结束，兼容 indentId 与 orderId）
 */
@Data
public class IndentOrderActionBo {

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单ID（msgInfo/finishIndent 兼容字段）")
    private Long indentId;
}
