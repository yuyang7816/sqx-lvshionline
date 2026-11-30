package com.sqx.app.consulting.appointment.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 某日可约时段（§4.8.1）
 */
@Data
public class ScheduleDayVo {

    @Schema(description = "日期 yyyy-MM-dd")
    private String date;

    @Schema(description = "日期标签，如今日/明天")
    private String dateLabel;

    @Schema(description = "时段列表")
    private List<ScheduleSlotVo> slots;
}
