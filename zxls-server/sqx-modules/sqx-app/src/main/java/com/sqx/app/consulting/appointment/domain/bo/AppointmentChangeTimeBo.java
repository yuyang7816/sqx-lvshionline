package com.sqx.app.consulting.appointment.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 律师改期入参（§4.8.2）
 */
@Data
public class AppointmentChangeTimeBo {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long orderId;

    @NotBlank(message = "预约时间不能为空")
    @Schema(description = "新预约时间 yyyy-MM-dd HH:mm:ss")
    private String appointTime;
}
