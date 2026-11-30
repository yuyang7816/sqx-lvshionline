package com.sqx.app.consulting.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 管理端经营看板
 */
@Data
public class AdminDashboardVo {

    @Schema(description = "今日成交额（实付，已支付及后续状态）")
    private BigDecimal todayGmv;

    @Schema(description = "累计成交额")
    private BigDecimal totalGmv;

    @Schema(description = "今日订单数")
    private Long todayOrderCount;

    @Schema(description = "累计订单数")
    private Long totalOrderCount;

    @Schema(description = "C端用户总数")
    private Long appUserTotal;

    @Schema(description = "今日新增用户")
    private Long todayNewUserCount;

    @Schema(description = "已通过律师数")
    private Long practitionerTotal;

    @Schema(description = "待审入驻")
    private Long pendingPractitionerAudit;

    @Schema(description = "退款中订单")
    private Long pendingRefund;

    @Schema(description = "待审提现")
    private Long pendingWithdraw;

    @Schema(description = "待处理举报")
    private Long pendingReport;

    @Schema(description = "待处理反馈")
    private Long pendingFeedback;

    @Schema(description = "今日退款金额")
    private BigDecimal todayRefundAmount;

    @Schema(description = "待结算订单数")
    private Long pendingSettleCount;

    @Schema(description = "今日会员订单数")
    private Long todayVipOrderCount;

    @Schema(description = "今日佣金金额")
    private BigDecimal todayCommissionAmount;

    @Schema(description = "逾期未咨询订单数")
    private Long overduePendingConsult;

    @Schema(description = "待审注销")
    private Long pendingLogoff;

    @Schema(description = "待审申诉")
    private Long pendingAppeal;
}
