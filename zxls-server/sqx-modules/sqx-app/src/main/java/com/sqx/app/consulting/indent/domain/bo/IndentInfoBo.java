package com.sqx.app.consulting.indent.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 订单详情别名入参（§4.9.7 POST /info）
 */
@Data
public class IndentInfoBo {

    @Schema(description = "订单ID（与 indentId 等价）")
    private Long orderId;

    @Schema(description = "订单ID（msgInfo 兼容字段）")
    private Long indentId;
}
