package com.sqx.app.consulting.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 看板 KPI 汇总（按筛选区间）
 */
@Data
public class DashboardSummaryVo {

    @Schema(description = "区间成交额")
    private BigDecimal gmv;

    @Schema(description = "区间订单数")
    private Long orderCount;

    @Schema(description = "区间支付订单数")
    private Long paidOrderCount;

    @Schema(description = "区间新增用户")
    private Long newUserCount;

    @Schema(description = "区间退款金额")
    private BigDecimal refundAmount;

    @Schema(description = "区间退款单数")
    private Long refundCount;

    @Schema(description = "区间会员订单数")
    private Long vipOrderCount;

    @Schema(description = "区间佣金金额")
    private BigDecimal commissionAmount;

    @Schema(description = "用户总数（当前）")
    private Long appUserTotal;

    @Schema(description = "已通过律师数（当前）")
    private Long practitionerTotal;
}
