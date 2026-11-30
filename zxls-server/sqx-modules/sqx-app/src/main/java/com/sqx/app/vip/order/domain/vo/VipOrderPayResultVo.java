package com.sqx.app.vip.order.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 会员订单支付结果查询
 */
@Data
public class VipOrderPayResultVo {

    @Schema(description = "订单状态：0待支付 1已支付 2已取消")
    private Integer orderStatus;

    @Schema(description = "是否已支付")
    private Boolean paid;
}
