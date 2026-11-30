package com.sqx.app.consulting.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 柱状图：用户增长
 */
@Data
public class DashboardBarVo {

    @Schema(description = "日期轴")
    private List<String> dates = new ArrayList<>();

    @Schema(description = "每日新增用户")
    private List<Long> newUserSeries = new ArrayList<>();
}
