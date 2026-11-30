package com.sqx.app.consulting.appointment.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 某日休息时段（§6 管理端）
 */
@Data
public class ScheduleRestDayBo {

    @Schema(description = "日期 yyyy-MM-dd")
    private String date;

    @Schema(description = "关闭时段 HH:mm 列表")
    private List<String> times;
}
