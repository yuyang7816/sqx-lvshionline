package com.sqx.app.consulting.indent.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 支付结果查询出参（§4.9.5）
 */
@Data
public class IndentPayResultVo {

    @Schema(description = "订单状态")
    private Integer orderStatus;

    @Schema(description = "是否已支付")
    private Boolean paid;
}
