package com.sqx.app.consulting.dashboard.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 经营看板统一时间筛选
 * rangeType: today / yesterday / last7Days / thisMonth / thisYear / custom
 */
@Data
public class DashboardRangeBo {

    @Schema(description = "快捷范围：today/yesterday/last7Days/thisMonth/thisYear/custom，默认 last7Days")
    private String rangeType;

    @Schema(description = "自定义开始时间，yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @Schema(description = "自定义结束时间，yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss")
    private String endTime;
}
