package com.sqx.app.vip.order.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 创建会员订单并支付出参
 */
@Data
public class VipOrderCreateAndPayVo {

    @Schema(description = "会员订单ID")
    private Long orderId;

    @Schema(description = "会员订单号")
    private String orderNo;

    @Schema(description = "支付金额")
    private BigDecimal payAmount;

    @Schema(description = "支付拉起参数（渠道返回 JSON 字符串）")
    private String payPayload;
}
