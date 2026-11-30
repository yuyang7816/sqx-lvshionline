package com.sqx.app.consulting.appointment.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 排班配置列表项（§6 管理端）
 */
@Data
public class ScheduleConfigListVo {

    @Schema(description = "律师ID")
    private Long practitionerId;

    @Schema(description = "律师姓名")
    private String practitionerName;

    @Schema(description = "律师手机号")
    private String practitionerPhone;

    @Schema(description = "工作开始 HH:mm")
    private String workStart;

    @Schema(description = "工作结束 HH:mm")
    private String workEnd;

    @Schema(description = "时段粒度（分钟）")
    private Integer slotMinutes;

    @Schema(description = "1启用自定义 0使用系统默认")
    private Integer status;

    @Schema(description = "是否已配置")
    private Boolean configured;

    @Schema(description = "休息日期数")
    private Integer restDayCount;
}
