package com.sqx.app.consulting.appointment.domain.bo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 某日预约列表入参（§4.10.2）
 */
@Data
public class AppointmentDayListBo {

    @NotBlank(message = "date不能为空")
    @Schema(description = "日期 yyyy-MM-dd")
    private String date;
}
