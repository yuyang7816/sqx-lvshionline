package com.sqx.app.consulting.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 看板待办（实时，不随区间变化）
 */
@Data
public class DashboardTodoVo {

    @Schema(description = "待审入驻")
    private Long pendingPractitionerAudit;

    @Schema(description = "退款中")
    private Long pendingRefund;

    @Schema(description = "待审提现")
    private Long pendingWithdraw;

    @Schema(description = "待处理举报")
    private Long pendingReport;

    @Schema(description = "待审申诉")
    private Long pendingAppeal;

    @Schema(description = "待处理反馈")
    private Long pendingFeedback;

    @Schema(description = "待结算订单")
    private Long pendingSettleCount;

    @Schema(description = "逾期未咨询")
    private Long overduePendingConsult;

    @Schema(description = "待审注销")
    private Long pendingLogoff;
}
