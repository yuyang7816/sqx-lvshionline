package com.sqx.app.consulting.appointment.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 保存排班配置（§6 管理端）
 */
@Data
public class ScheduleConfigSaveBo {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long practitionerId;

    @NotBlank(message = "工作开始时间不能为空")
    @Schema(description = "工作开始 HH:mm")
    private String workStart;

    @NotBlank(message = "工作结束时间不能为空")
    @Schema(description = "工作结束 HH:mm")
    private String workEnd;

    @NotNull(message = "时段粒度不能为空")
    @Schema(description = "时段粒度（分钟）")
    private Integer slotMinutes;

    @Schema(description = "1启用自定义 0使用系统默认")
    private Integer status;

    @Schema(description = "休息/关闭时段")
    private List<ScheduleRestDayBo> restDays;
}
