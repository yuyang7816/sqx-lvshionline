package com.sqx.app.consulting.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 折线趋势：成交额 + 订单量
 */
@Data
public class DashboardTrendVo {

    @Schema(description = "日期轴 yyyy-MM-dd")
    private List<String> dates = new ArrayList<>();

    @Schema(description = "每日成交额")
    private List<BigDecimal> gmvSeries = new ArrayList<>();

    @Schema(description = "每日订单数")
    private List<Long> orderSeries = new ArrayList<>();
}
