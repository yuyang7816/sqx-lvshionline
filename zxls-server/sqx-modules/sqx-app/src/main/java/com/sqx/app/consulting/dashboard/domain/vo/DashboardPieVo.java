package com.sqx.app.consulting.dashboard.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 饼图数据
 */
@Data
public class DashboardPieVo {

    @Schema(description = "饼图切片")
    private List<Slice> items = new ArrayList<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Slice {
        @Schema(description = "名称")
        private String name;
        @Schema(description = "数值")
        private BigDecimal value;
    }
}
