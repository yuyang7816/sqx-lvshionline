package com.sqx.app.consulting.practitioner.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 工作台「今日待办」按日卡片
 */
@Data
public class WorkbenchTodoDayVo {

    @Schema(description = "日期 yyyy-MM-dd")
    private String date;

    @Schema(description = "今天/明天/后天")
    private String dayLabel;

    @Schema(description = "日期展示，如 8月23日")
    private String dateLabel;

    @Schema(description = "预约人数")
    private Integer count;
}
