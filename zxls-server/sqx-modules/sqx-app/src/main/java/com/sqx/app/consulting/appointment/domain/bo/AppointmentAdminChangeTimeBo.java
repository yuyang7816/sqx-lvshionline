package com.sqx.app.consulting.appointment.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 管理端改期入参
 */
@Data
public class AppointmentAdminChangeTimeBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long orderId;

    @NotBlank(message = "预约时间不能为空")
    @Schema(description = "新预约时间 yyyy-MM-dd HH:mm:ss")
    private String appointTime;

    @Schema(description = "操作人用户ID（管理端账号）")
    private Long operatorUserId;

    @Schema(description = "改期备注")
    private String remark;
}
