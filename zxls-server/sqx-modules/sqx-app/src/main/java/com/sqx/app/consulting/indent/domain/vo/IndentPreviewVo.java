package com.sqx.app.consulting.indent.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 下单预览计价出参（§4.9.1）
 */
@Data
public class IndentPreviewVo {

    @Schema(description = "原价")
    private BigDecimal originalAmount;

    @Schema(description = "会员折扣金额")
    private BigDecimal vipDiscountAmount;

    @Schema(description = "优惠券抵扣金额")
    private BigDecimal couponAmount;

    @Schema(description = "实付金额")
    private BigDecimal payAmount;

    @Schema(description = "图文咨询价格")
    private BigDecimal graphicPrice;

    @Schema(description = "电话咨询价格")
    private BigDecimal phonePrice;

    @Schema(description = "是否会员")
    private Boolean isVip;

    @Schema(description = "是否可下单")
    private Boolean canOrder;

    @Schema(description = "不可下单原因")
    private String forbidReason;

    @Schema(description = "律师在线状态 0离线 1在线")
    private Integer onlineStatus;
}
