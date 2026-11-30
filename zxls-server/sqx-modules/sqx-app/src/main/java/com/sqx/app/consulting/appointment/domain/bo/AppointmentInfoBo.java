package com.sqx.app.consulting.appointment.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 预约详情入参（§4.10.3）
 */
@Data
public class AppointmentInfoBo {

    @NotNull(message = "orderId不能为空")
    @Schema(description = "订单ID")
    private Long orderId;
}
