package com.sqx.app.consulting.appointment.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 排班配置详情（§6 管理端）
 */
@Data
public class ScheduleConfigInfoBo {

    @NotNull(message = "律师ID不能为空")
    @Schema(description = "律师ID")
    private Long practitionerId;
}
