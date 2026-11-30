package com.sqx.app.consulting.appointment.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 某日预约列表出参（§4.10.2 records）
 */
@Data
public class AppointmentDayListVo {

    @Schema(description = "预约卡片列表")
    private List<AppointmentCardVo> records;
}
