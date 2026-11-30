package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 律师工作台汇总 VO
 */
@Data
public class PractitionerWorkbenchSummaryVo {

    @Schema(description = "累计咨询数")
    private Long consultCount;

    @Schema(description = "评价数")
    private Long evaluateCount;

    @Schema(description = "粉丝数")
    private Long fansCount;

    @Schema(description = "可提现余额")
    private BigDecimal walletAmount;

    @Schema(description = "今日预约数")
    private Long todayAppointCount;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "职称")
    private String professionalTitle;

    @Schema(description = "是否平台认证")
    private Boolean certified;

    @Schema(description = "在线状态 0离线 1在线")
    private Integer onlineStatus;

    @Schema(description = "今日待咨询数")
    private Long todayPendingCount;

    @Schema(description = "今日咨询中数")
    private Long todayConsultingCount;

    @Schema(description = "今日已咨询数")
    private Long todayFinishedCount;

    @Schema(description = "昨日评价数（昨天一整天，Asia/Shanghai）")
    private Long yesterdayEvaluateCount;

    @Schema(description = "昨日收益（昨天一整天已完成收入流水合计，Asia/Shanghai）")
    private BigDecimal yesterdayIncome;

    @Schema(description = "今日待办（今天/明天/后天）")
    private List<WorkbenchTodoDayVo> todoDays = new ArrayList<>();

    @Schema(description = "今日待办提示文案")
    private String todayTodoTip;
}
